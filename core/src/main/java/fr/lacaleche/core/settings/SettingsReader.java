package fr.lacaleche.core.settings;

import org.spongepowered.configurate.ConfigurationNode;

import java.util.List;
import java.util.function.Function;

/**
 * Reads the keys of a section. A key that is missing or wrong is noted and the reading goes on, with an empty value
 * in its place: {@link SettingsFile#read} tells every mistake at the end, and gives nothing back.
 */
public final class SettingsReader {

    private final ConfigurationNode node;
    private final String path;
    private final List<String> mistakes;

    SettingsReader(ConfigurationNode node, String path, List<String> mistakes) {
        this.node = node;
        this.path = path;
        this.mistakes = mistakes;
    }

    /** @param example what a good value looks like, for whoever forgot the key */
    public String requiredText(String key, String example) {
        String text = this.scalar(key, example);
        if (text != null) return text;

        if (this.isSingle(key)) this.note(key, "missing. Write it, as in '%s: %s'".formatted(key, example));
        return "";
    }

    public String text(String key, String otherwise) {
        String text = this.scalar(key, otherwise);
        return text == null ? otherwise : text;
    }

    public int number(String key, int otherwise) {
        String text = this.scalar(key, String.valueOf(otherwise));
        if (text == null) return otherwise;

        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException exception) {
            this.note(key, "'%s' is not a whole number. Write one, as in '%s: %d'".formatted(text, key, otherwise));
            return otherwise;
        }
    }

    public boolean flag(String key, boolean otherwise) {
        String text = this.scalar(key, String.valueOf(otherwise));
        if (text == null) return otherwise;

        if (!text.equalsIgnoreCase("true") && !text.equalsIgnoreCase("false"))
            this.note(key, "'%s' is neither true nor false. Write '%s: true' or '%s: false'".formatted(text, key, key));
        return Boolean.parseBoolean(text);
    }

    /** A password or a token, empty when the key is missing. No message ever shows it. */
    public Secret secret(String key) {
        String text = this.scalar(key, "\"...\"");
        return new Secret(text == null ? "" : text);
    }

    /** @return null when the file does not have the section */
    public <T> T section(String key, Function<SettingsReader, T> reader) {
        ConfigurationNode section = this.node.node(key);
        if (section.virtual()) return null;

        if (!section.isMap()) {
            this.note(key, "a section is expected. Write its keys below it, two spaces to the right, or take it away");
            return null;
        }
        return reader.apply(new SettingsReader(section, this.path + key + ".", this.mistakes));
    }

    /** @return null for a key that is missing, blank, or noted as wrong */
    private String scalar(String key, String example) {
        if (!this.isSingle(key)) {
            this.note(key, "a single value is expected. Write it on the same line, as in '%s: %s'".formatted(key, example));
            return null;
        }
        String text = this.node.node(key).getString("");
        return text.isBlank() ? null : text;
    }

    private boolean isSingle(String key) {
        ConfigurationNode value = this.node.node(key);
        return !value.isMap() && !value.isList();
    }

    private void note(String key, String mistake) {
        this.mistakes.add(this.path + key + ": " + mistake);
    }
}
