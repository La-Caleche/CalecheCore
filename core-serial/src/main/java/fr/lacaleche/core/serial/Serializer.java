package fr.lacaleche.core.serial;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.lacaleche.core.serial.json.ValueReader;
import fr.lacaleche.core.serial.json.ValueWriter;
import fr.lacaleche.core.serial.type.SerialTypeCache;

import java.lang.reflect.Type;
import java.util.Locale;
import java.util.Map;

/**
 * Records to the texts servers send each other, and back. The texts are those of Core 2, byte for byte: servers of
 * both versions talk to each other.
 *
 * <p>A record needs {@link fr.lacaleche.core.serial.type.SerialName}. Its components are written in their order.
 */
public final class Serializer {

    private final ObjectMapper mapper = new ObjectMapper();
    private final SerialTypeCache types = new SerialTypeCache();
    private final ValueWriter writer = new ValueWriter(this.types);
    private final ValueReader reader = new ValueReader(this.types);

    public String write(Record object) {
        return this.write(object, Map.of());
    }

    /** @param more fields that follow the record's own, in the map's order */
    public String write(Record object, Map<String, ?> more) {
        try {
            return this.mapper.writeValueAsString(this.writer.object(object, more));
        } catch (JsonProcessingException exception) {
            throw new SerialException("Unable to write a %s".formatted(object.getClass().getName()), exception);
        }
    }

    public <T extends Record> T read(String text, Class<T> type) {
        return this.read(text).as(type);
    }

    /** The messages never quote the whole text: they end in the logs, and a text can hold what nobody should read there. */
    public SerialObject read(String text) {
        JsonNode node;
        try {
            node = this.mapper.readTree(text);
        } catch (JsonProcessingException exception) {
            // Without its cause, whose message quotes the text.
            JsonLocation place = exception.getLocation();
            throw new SerialException("Not a JSON text" + (place == null ? "" : ", from its character " + (place.getCharOffset() + 1)));
        }
        if (!node.isObject()) throw new SerialException("Not an object: " + node.getNodeType().name().toLowerCase(Locale.ROOT));

        return new SerialObject(node, this.reader);
    }

    /**
     * Looks at a type before its first value: what it holds, and the records it leads to.
     *
     * @throws SerialException when its values could never be written, with every mistake of the first wrong record
     */
    public void check(Type type) {
        this.types.check(type);
    }
}
