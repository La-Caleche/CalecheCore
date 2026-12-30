package fr.lacaleche.core.time;

import java.time.DateTimeException;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * The date at the end of a length of time that someone typed: {@code 30s}, {@code 5m}, {@code 2h}, {@code 1d},
 * {@code 3w}, {@code 1mo}, {@code 1y}, or {@code def} for ever.
 *
 * @param input what was typed
 * @param date  null for ever
 */
public record DurationDate(String input, LocalDateTime date) {

    /** @return nothing when the input is not a length of time, or ends after the last year Java can count */
    public static Optional<DurationDate> read(String input, LocalDateTime now) {
        DurationFormat format = DurationFormat.of(input).orElse(null);
        if (format == null) return Optional.empty();
        if (format == DurationFormat.FOR_EVER) return Optional.of(new DurationDate(input, null));

        try {
            return Optional.of(new DurationDate(input, now.plus(format.amountIn(input), format.unit())));
        } catch (NumberFormatException | DateTimeException exception) {
            return Optional.empty();
        }
    }

    public boolean isForEver() {
        return this.date == null;
    }
}
