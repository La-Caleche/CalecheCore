package fr.lacaleche.core.sql.morph.builder;

import java.io.InputStream;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.ZonedDateTime;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** A column and a value. */
public abstract class KeyValue {

    private final String key;
    private final Object value;

    protected KeyValue(String key, Object value) {
        this.key = key;
        this.value = value;
    }

    /** What the query's text says of it. */
    public abstract String toQuery();

    public String getKey() {
        return this.key;
    }

    /** @return the value as the driver takes it: a UUID, an enum constant and what it does not know become their text */
    public Object getValue() {
        boolean known = this.value == null
                || this.value instanceof String
                || this.value instanceof Number
                || this.value instanceof Boolean
                || this.value instanceof byte[]
                || this.value instanceof LocalDate
                || this.value instanceof LocalTime
                || this.value instanceof LocalDateTime
                || this.value instanceof OffsetTime
                || this.value instanceof OffsetDateTime
                || this.value instanceof ZonedDateTime
                || this.value instanceof Duration
                || this.value instanceof Date
                || this.value instanceof Calendar
                || this.value instanceof InputStream
                || this.value instanceof List<?>
                || this.value instanceof Set<?>
                || this.value instanceof Stream<?>;
        return known ? this.value : this.value.toString();
    }
}
