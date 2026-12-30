package fr.lacaleche.core.time;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The inputs and what they give are what the 2.0.9 jar answers, run on the same list. */
class DurationDateTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 31, 12, 0);

    @ParameterizedTest
    @CsvSource({
            "30s,  2027-01-31T12:00:30",
            "5m,   2027-01-31T12:05",
            "2h,   2027-01-31T14:00",
            "1d,   2027-02-01T12:00",
            "3w,   2027-02-21T12:00",
            "1mo,  2027-02-28T12:00",
            "1y,   2028-01-31T12:00",
            "0s,   2027-01-31T12:00",
            "007d, 2027-02-07T12:00"
    })
    void addsTheLengthToNow(String input, LocalDateTime end) {
        assertEquals(Optional.of(new DurationDate(input, end)), DurationDate.read(input, NOW));
    }

    @ParameterizedTest
    @ValueSource(strings = {"def", "DEF"})
    void hasNoDateForEver(String input) {
        DurationDate duration = DurationDate.read(input, NOW).orElseThrow();

        assertTrue(duration.isForEver());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "5", "m", "5M", "1d12h", "-5m", "5 m", " 5m", "01:02:2030", "01/02/2030"})
    void refusesWhatIsNotALength(String input) {
        assertEquals(Optional.empty(), DurationDate.read(input, NOW));
    }

    /** Core 2 threw a NumberFormatException and a DateTimeException there. */
    @ParameterizedTest
    @ValueSource(strings = {"99999999999d", "2147483647y"})
    void refusesALengthTooLongToCount(String input) {
        assertEquals(Optional.empty(), DurationDate.read(input, NOW));
    }

    @Test
    void proposesTheWaysToTypeOne() {
        List<String> suggestions = Arrays.stream(DurationFormat.values()).map(DurationFormat::suggestion).toList();

        assertEquals(List.of("?s", "?m", "?h", "?d", "?w", "?mo", "?y", "def"), suggestions);
    }
}
