package fr.lacaleche.core.sql.morph.builder;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.Year;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The classes Core 2.0.9 gave to the driver as they are, and bytes, and those it gave as a text. */
class KeyValueTest {

    static List<Object> givenAsTheyAre() {
        return List.of("spawn", 3, true, LocalDate.MIN, LocalTime.NOON, LocalDateTime.MIN, OffsetTime.MIN, OffsetDateTime.MIN,
                ZonedDateTime.parse("2024-03-01T10:00:00Z"), Duration.ZERO, new byte[]{1, 2});
    }

    static List<Object> givenAsTheirText() {
        return List.of(Instant.EPOCH, Year.of(2024), UUID.fromString("99999999-8888-7777-6666-555555555555"), Order.Direction.ASC);
    }

    @ParameterizedTest
    @MethodSource("givenAsTheyAre")
    void isGivenAsItIs(Object value) {
        assertSame(value, new Where("at", value).getValue());
    }

    @ParameterizedTest
    @MethodSource("givenAsTheirText")
    void isGivenAsItsText(Object value) {
        assertEquals(value.toString(), new Where("at", value).getValue());
    }
}
