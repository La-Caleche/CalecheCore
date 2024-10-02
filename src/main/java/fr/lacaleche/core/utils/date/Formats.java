package fr.lacaleche.core.utils.date;

public enum Formats {
    SECONDS("?s"),
    MINUTES("?m"),
    HOURS("?h"),
    DAYS("?d"),
    WEEKS("?w"),
    MONTHS("?mo"),
    YEARS("?y"),
    DATE("dd:MM:yyyy"),
    DEF("def");

    private final String completer;

    Formats(String completer) {
        this.completer = completer;
    }

    public String getCompleter() {
        return completer;
    }

    public String parser() {
        return completer.replace("?", "");
    }

    public static Formats match(String value) {
        for (Formats formats : values()) {
            if (DateParser.getParser(formats).match(value)) return formats;
        }
        return null;
    }
}
