package fr.lacaleche.core.settings;

/** A password, or a token: it never shows in a log, whatever prints the settings that hold it. */
public record Secret(String value) {

    @Override
    public String toString() {
        return "***";
    }
}
