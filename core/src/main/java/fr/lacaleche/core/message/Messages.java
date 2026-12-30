package fr.lacaleche.core.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The texts of a server, by key and locale, looked for in its sources in the order they are given.
 * A text marks the place of an argument with {@code #{name}}. Colours are not known here.
 */
public final class Messages {

    private static final Logger LOGGER = LoggerFactory.getLogger(Messages.class);
    private static final Pattern ARGUMENT = Pattern.compile("#\\{([^}]+)}");

    private final String defaultLocale;
    private final List<MessageSource> sources;
    private final Set<String> missingKeys = ConcurrentHashMap.newKeySet();

    /** @param defaultLocale the locale that has every text, used when another one misses it */
    public Messages(String defaultLocale, List<MessageSource> sources) {
        this.defaultLocale = defaultLocale;
        this.sources = List.copyOf(sources);
    }

    public String defaultLocale() {
        return this.defaultLocale;
    }

    public String text(String locale, String key) {
        return this.text(locale, key, Map.of());
    }

    /**
     * The text in this locale, in the default one when it is missing there, and at last the key itself.
     * An argument the text does not use is ignored, and a place without its argument stays as it is written.
     */
    public String text(String locale, String key, Map<String, ?> arguments) {
        String text = this.find(locale, key)
                .or(() -> this.find(this.defaultLocale, key))
                .orElse(null);
        if (text != null) return fill(text, arguments);

        if (this.missingKeys.add(key))
            LOGGER.warn("No text for {}, neither in {} nor in {}: players see the key", key, locale, this.defaultLocale);
        return key;
    }

    private Optional<String> find(String locale, String key) {
        for (MessageSource source : this.sources) {
            Optional<String> text = source.find(locale, key);
            if (text.isPresent()) return text;
        }
        return Optional.empty();
    }

    /** In one pass, so that a player who types {@code #{name}} in an argument does not have it filled in turn. */
    private static String fill(String text, Map<String, ?> arguments) {
        return ARGUMENT.matcher(text).replaceAll(place -> {
            String name = place.group(1);
            return Matcher.quoteReplacement(arguments.containsKey(name) ? String.valueOf(arguments.get(name)) : place.group());
        });
    }
}
