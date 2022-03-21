package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.KeyValueQuery;

import java.io.InputStream;
import java.time.*;

abstract class KeyValue implements KeyValueQuery {

    private String key;
    private Object value;

    public KeyValue(String key, Object value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public String getKey() {
        return key;
    }

    @Override
    public Object getValue() {
        if (value instanceof String ||
                value instanceof LocalDate ||
                value instanceof LocalTime ||
                value instanceof LocalDateTime ||
                value instanceof OffsetTime ||
                value instanceof OffsetDateTime ||
                value instanceof ZonedDateTime ||
                value instanceof Duration ||
                value instanceof java.sql.Date ||
                value instanceof java.sql.Timestamp ||
                value instanceof java.sql.Time ||
                value instanceof java.util.Date ||
                value instanceof java.util.Calendar ||
                value instanceof InputStream ||
                value instanceof Boolean ||
                value instanceof Number
        ) return value;
        return value.toString();
    }
}
