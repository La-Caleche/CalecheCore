package fr.lacaleche.core.settings;

import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads a settings file, {@code caleche.yml}, into the records of a server. */
public final class SettingsFile {

    private static final Pattern LINE_OF_A_MISTAKE = Pattern.compile("line (\\d+), column");

    private SettingsFile() {
    }

    /**
     * Reads the whole file with a method such as {@link CalecheSettings#read}, or one that also reads a server's own sections.
     *
     * @throws SettingsException when the file is missing, is not YAML, or has mistakes: all of them at once
     */
    public static <T> T read(Path file, Function<SettingsReader, T> reader) {
        if (!Files.isRegularFile(file))
            throw new SettingsException(file, List.of("no such file. Write it, with at least 'appName' and 'host': the README of core shows a whole one"));

        List<String> mistakes = new ArrayList<>();
        T settings = reader.apply(new SettingsReader(load(file), "", mistakes));
        if (!mistakes.isEmpty()) throw new SettingsException(file, mistakes);

        return settings;
    }

    private static ConfigurationNode load(Path file) {
        ConfigurationNode root;
        try {
            root = YamlConfigurationLoader.builder().path(file).build().load();
        } catch (ConfigurateException exception) {
            throw new SettingsException(file, List.of(describe(exception)));
        }
        if (!root.empty() && !root.isMap())
            throw new SettingsException(file, List.of("no keys in it. Write each on its line, as in 'host: build'"));

        return root;
    }

    /** The parser quotes the lines around a mistake, so a password with them: only their numbers are told, and the cause is left out. */
    private static String describe(ConfigurateException exception) {
        List<String> lines = new ArrayList<>();
        if (exception.getCause() != null) {
            Matcher matcher = LINE_OF_A_MISTAKE.matcher(String.valueOf(exception.getCause().getMessage()));
            while (matcher.find()) lines.add(matcher.group(1));
        }
        if (lines.isEmpty()) return "it cannot be read as YAML. Check that it is a text file in UTF-8, and that this server may read it";

        String where = lines.getFirst().equals(lines.getLast())
                ? "line " + lines.getFirst()
                : "between line " + lines.getFirst() + " and line " + lines.getLast();
        return where + ": this is not YAML. Check the spaces before the keys, and write between quotes a text that holds ': ', ' #', or starts with a sign";
    }
}
