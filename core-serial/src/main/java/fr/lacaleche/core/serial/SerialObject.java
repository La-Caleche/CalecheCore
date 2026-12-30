package fr.lacaleche.core.serial;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.serial.json.ValueReader;

import java.lang.reflect.Type;

/** A text that was read, and not yet made into a record: its fields can be looked at first. */
public final class SerialObject {

    private final JsonNode node;
    private final ValueReader reader;

    SerialObject(JsonNode node, ValueReader reader) {
        this.node = node;
        this.reader = reader;
    }

    public boolean has(String field) {
        return this.node.hasNonNull(field);
    }

    /** @return the field, or null when the text does not have it */
    public <T> T field(String field, Class<T> type) {
        return type.cast(this.reader.value(this.node.get(field), type, field));
    }

    /** @param type may be a {@code List<...>}, as a record's component gives it */
    public Object field(String field, Type type) {
        return this.reader.value(this.node.get(field), type, field);
    }

    /** @return the field as it reads, whatever it is, or null when the text does not have it */
    public String asText(String field) {
        if (!this.has(field)) return null;

        JsonNode value = this.node.get(field);
        return value.isValueNode() ? value.asText() : value.toString();
    }

    public <T extends Record> T as(Class<T> type) {
        return type.cast(this.reader.object(this.node, type));
    }
}
