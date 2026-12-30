package fr.lacaleche.core.time;

import java.time.temporal.ChronoUnit;
import java.util.Optional;

/** The ways to type a length of time: a whole number and its letter, or {@code def} for ever. */
public enum DurationFormat {

    SECONDS("s", ChronoUnit.SECONDS),
    MINUTES("m", ChronoUnit.MINUTES),
    HOURS("h", ChronoUnit.HOURS),
    DAYS("d", ChronoUnit.DAYS),
    WEEKS("w", ChronoUnit.WEEKS),
    MONTHS("mo", ChronoUnit.MONTHS),
    YEARS("y", ChronoUnit.YEARS),
    FOR_EVER("def", ChronoUnit.FOREVER);

    private final String letters;
    private final ChronoUnit unit;

    DurationFormat(String letters, ChronoUnit unit) {
        this.letters = letters;
        this.unit = unit;
    }

    /** What a command proposes: {@code ?d}, where the question mark stands for the number. */
    public String suggestion() {
        return this == FOR_EVER ? this.letters : "?" + this.letters;
    }

    static Optional<DurationFormat> of(String input) {
        for (DurationFormat format : values()) {
            if (format.matches(input)) return Optional.of(format);
        }
        return Optional.empty();
    }

    ChronoUnit unit() {
        return this.unit;
    }

    int amountIn(String input) {
        return Integer.parseInt(input.substring(0, input.length() - this.letters.length()));
    }

    private boolean matches(String input) {
        return this == FOR_EVER ? input.equalsIgnoreCase(this.letters) : input.matches("[0-9]+" + this.letters);
    }
}
