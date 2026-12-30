package fr.lacaleche.core.serial.json;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.serial.SerialException;
import fr.lacaleche.core.serial.type.SerialType;
import fr.lacaleche.core.serial.type.SerialTypeCache;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The tree of a text to values. What a value becomes is said by the type it is read as, never by a class named in
 * the text: a text cannot make this server load a class.
 */
public final class ValueReader {

    private static final int LONGEST_SHOWN = 40;

    private final SerialTypeCache types;

    public ValueReader(SerialTypeCache types) {
        this.types = types;
    }

    /** @param where the value's place, for the messages */
    public Object value(JsonNode node, Type type, String where) {
        Class<?> raw = type instanceof ParameterizedType generic ? (Class<?>) generic.getRawType() : (Class<?>) type;
        if (node == null || node.isNull()) return nothing(raw);

        if (raw == String.class) return expect(node.isTextual(), node, "a text", where).textValue();
        if (raw == int.class || raw == Integer.class)
            return expect(node.isIntegralNumber() && node.canConvertToInt(), node, "a whole number", where).intValue();
        if (raw == long.class || raw == Long.class)
            return expect(node.isIntegralNumber() && node.canConvertToLong(), node, "a whole number", where).longValue();
        if (raw == double.class || raw == Double.class) return real(node, where);
        if (raw == boolean.class || raw == Boolean.class)
            return expect(node.isBoolean(), node, "true or false", where).booleanValue();
        if (raw == UUID.class) return uuid(node, where);
        if (raw.isEnum()) return constant(node, raw, where);
        if (raw == List.class) return this.list(node, argument(type, 0), where);
        if (raw == Map.class) return this.map(node, argument(type, 1), where);
        return this.object(node, raw);
    }

    /** A field the text does not have, from another version, is nothing, or zero. */
    public Object object(JsonNode node, Class<?> type) {
        SerialType shape = this.types.of(type);
        expect(node.isObject(), node, "an object", type.getSimpleName());
        Object[] values = shape.fields().stream()
                .map(field -> this.value(node.get(field.name()), field.type(), type.getSimpleName() + "." + field.name()))
                .toArray();
        return shape.create(values);
    }

    private List<Object> list(JsonNode node, Type element, String where) {
        JsonNode values = node.path("values");
        expect(values.isArray(), node, "a list as Core 2 writes it", where);

        List<Object> list = new ArrayList<>();
        values.forEach(value -> list.add(this.value(value, element, where)));
        return list;
    }

    private Map<String, Object> map(JsonNode node, Type element, String where) {
        JsonNode values = node.path("values");
        expect(values.isObject(), node, "a map as Core 2 writes it", where);

        Map<String, Object> map = new LinkedHashMap<>();
        values.forEachEntry((key, value) -> map.put(key, this.value(value, element, where + "." + key)));
        return map;
    }

    /** JSON has no number for these three: Core 2 writes them as texts, and so does Core 3. */
    private static double real(JsonNode node, String where) {
        return switch (node.textValue()) {
            case "NaN" -> Double.NaN;
            case "Infinity" -> Double.POSITIVE_INFINITY;
            case "-Infinity" -> Double.NEGATIVE_INFINITY;
            case null, default -> expect(node.isNumber(), node, "a number", where).doubleValue();
        };
    }

    private static UUID uuid(JsonNode node, String where) {
        try {
            return UUID.fromString(node.asText());
        } catch (IllegalArgumentException exception) {
            throw new SerialException("%s is %s, not a UUID".formatted(where, shown(node)), exception);
        }
    }

    private static Object constant(JsonNode node, Class<?> type, String where) {
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> ((Enum<?>) constant).name().equals(node.textValue()))
                .findFirst()
                .orElseThrow(() -> new SerialException("%s is %s, which is not one of %s"
                        .formatted(where, shown(node), Arrays.toString(type.getEnumConstants()))));
    }

    private static JsonNode expect(boolean right, JsonNode node, String expected, String where) {
        if (!right) throw new SerialException("%s is %s, not %s".formatted(where, shown(node), expected));
        return node;
    }

    /** Enough to find the mistake, never a whole text: it ends in the logs. */
    private static String shown(JsonNode node) {
        if (node.isContainerNode()) return node.isArray() ? "an array" : "an object";

        String text = node.toString();
        return text.length() <= LONGEST_SHOWN ? text : text.substring(0, LONGEST_SHOWN) + "...";
    }

    private static Type argument(Type type, int index) {
        return ((ParameterizedType) type).getActualTypeArguments()[index];
    }

    private static Object nothing(Class<?> type) {
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == double.class) return 0D;
        return type == boolean.class ? false : null;
    }
}
