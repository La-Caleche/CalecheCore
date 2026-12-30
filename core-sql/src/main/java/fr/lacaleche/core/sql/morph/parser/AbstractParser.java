package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;

/** What the parsers share: the name of a column, and how a model is given a value. */
public abstract class AbstractParser implements Parser {

    /** @param declared the column its annotation gives, blank or {@code "."} for the field's name */
    protected String column(Field field, String declared) {
        return ModelAnnotations.columnOf(field, declared).replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT);
    }

    /** Gives the field its value, and remembers it as the one the table has. A null leaves both as they are. */
    protected void setValue(Reflect model, String field, Object value) {
        if (value == null) return;

        Object converted = this.fromDatabase(value);
        Map<String, Object> cachedValues = model.get("cachedValues");
        cachedValues.put(field, converted);
        model.set(field, converted);
    }

    /** The driver gives a Timestamp for a {@code TIMESTAMP}, and a LocalDateTime for a {@code DATETIME}, which is not read. */
    private Object fromDatabase(Object value) {
        if (value instanceof Timestamp timestamp) return timestamp.toLocalDateTime();
        return value instanceof LocalDateTime ? null : value;
    }
}
