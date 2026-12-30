package fr.lacaleche.core.message;

import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * The texts that come with the server's code, in {@code lang/<locale>.yml}: a line for each key, its text between quotes.
 * Several jars can each bring their own files. A library whose classes are packed in the jar of a plugin keeps its files in
 * a folder of its own, or those of the plugin would take their place.
 */
public final class JarMessages implements MessageSource {

    /**
     * YAML takes a # that follows a space for the start of a comment, unless the text is between quotes. It reads
     * {@code hello: Welcome #{player}!} as {@code Welcome}, and {@code hello: "Welcome #{player}!"} whole.
     */
    private static final Pattern ARGUMENT_LOST_IN_A_COMMENT = Pattern.compile("\\s*[^#\\s][^:]*:\\s+(?![\"'|>])(?:.*\\s)?#\\{.*");

    private final Map<String, Map<String, String>> textsByLocale;

    private JarMessages(Map<String, Map<String, String>> textsByLocale) {
        this.textsByLocale = textsByLocale;
    }

    /**
     * Reads the files of these locales, wherever this loader finds them.
     *
     * @throws IllegalArgumentException when a locale has no file or a text is badly written, with every mistake of every file
     */
    public static JarMessages read(ClassLoader loader, String... locales) {
        return JarMessages.read(loader, List.of("lang"), locales);
    }

    /**
     * Reads the files of these locales in several folders. A text that is in two folders is that of the first one.
     *
     * @param folders such as {@code lang}: each locale has its file in one of them at least
     * @throws IllegalArgumentException when a locale has no file or a text is badly written, with every mistake of every file
     */
    public static JarMessages read(ClassLoader loader, List<String> folders, String... locales) {
        Map<String, Map<String, String>> textsByLocale = new HashMap<>();
        List<String> mistakes = new ArrayList<>();
        for (String locale : locales) {
            List<String> paths = folders.stream().map(folder -> "%s/%s.yml".formatted(folder, locale)).toList();
            Map<String, String> texts = new HashMap<>();
            boolean hasAFile = false;
            for (String path : paths) {
                for (String content : contentsOf(loader, path)) {
                    readFile(path, content, mistakes).forEach(texts::putIfAbsent);
                    hasAFile = true;
                }
            }
            if (!hasAFile)
                mistakes.add(String.join(" or ", paths) + ": no such file. Add it to the resources, or take its locale away");
            textsByLocale.put(locale, texts);
        }
        if (!mistakes.isEmpty()) throw new IllegalArgumentException("The texts of the jar have mistakes:" + mistakes.stream()
                .map(mistake -> "\n - " + mistake)
                .collect(Collectors.joining()));

        return new JarMessages(textsByLocale);
    }

    @Override
    public Optional<String> find(String locale, String key) {
        return Optional.ofNullable(this.textsByLocale.getOrDefault(locale, Map.of()).get(key));
    }

    private static List<String> contentsOf(ClassLoader loader, String path) {
        List<String> contents = new ArrayList<>();
        try {
            for (URL file : Collections.list(loader.getResources(path))) {
                try (InputStream stream = file.openStream()) {
                    contents.add(new String(stream.readAllBytes(), StandardCharsets.UTF_8));
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Cannot read %s in the jar".formatted(path), exception);
        }
        return contents;
    }

    private static Map<String, String> readFile(String path, String content, List<String> mistakes) {
        Map<String, String> texts = new HashMap<>();
        try {
            ConfigurationNode root = YamlConfigurationLoader.builder()
                    .source(() -> new BufferedReader(new StringReader(content)))
                    .build()
                    .load();
            readTexts(path, "", root, texts, mistakes);
            noteLostArguments(path, content, texts, mistakes);
        } catch (ConfigurateException exception) {
            mistakes.add("%s is not YAML: %s".formatted(path, exception.getCause() == null ? exception.getMessage() : exception.getCause().getMessage()));
        }
        return texts;
    }

    private static void noteLostArguments(String path, String content, Map<String, String> texts, List<String> mistakes) {
        List<String> lines = content.lines().toList();
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (!ARGUMENT_LOST_IN_A_COMMENT.matcher(line).matches()) continue;

            boolean insideALongText = texts.values().stream().anyMatch(text -> text.contains(line.strip()));
            if (!insideALongText)
                mistakes.add("%s, line %d: write the text between quotes, or YAML takes what follows # for a comment".formatted(path, index + 1));
        }
    }

    private static void readTexts(String path, String prefix, ConfigurationNode node, Map<String, String> texts, List<String> mistakes) {
        node.childrenMap().forEach((name, child) -> {
            String key = prefix + name;
            if (child.isMap()) {
                readTexts(path, key + ".", child, texts, mistakes);
            } else if (child.raw() instanceof String text) {
                texts.put(key, text);
            } else {
                mistakes.add("%s, %s: YAML does not read a text there. Write it between quotes".formatted(path, key));
            }
        });
    }
}
