package fr.lacaleche.core.serial.json;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.serial.SerialException;
import fr.lacaleche.core.serial.type.SerialType;
import fr.lacaleche.core.serial.type.SerialTypeCache;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Values to the tree Core 2 makes of them, keys in the same order.
 *
 * <p>Core 2 puts two marks on every object, and expects the names of its own classes in them: it does not read a text
 * without them, or with others.
 */
public final class ValueWriter {

    private static final String STRATEGY = "__strategy";
    private static final String CLASS = "__class";
    private static final String OBJECT = "fr.lacaleche.core.utils.seripet.strategy.strategies.DefaultStrategy";
    private static final String LIST = "fr.lacaleche.core.utils.seripet.strategy.strategies.ListStrategy";
    private static final String MAP = "fr.lacaleche.core.utils.seripet.strategy.strategies.MapStrategy";

    private static final JsonNodeFactory NODES = JsonNodeFactory.instance;

    private final SerialTypeCache types;

    public ValueWriter(SerialTypeCache types) {
        this.types = types;
    }

    /** @param more what follows the record's own fields, before the marks */
    public ObjectNode object(Object object, Map<String, ?> more) {
        SerialType type = this.types.of(object.getClass());
        ObjectNode node = NODES.objectNode();
        for (SerialType.Field field : type.fields()) {
            node.set(field.name(), this.value(field.of(object), object.getClass().getSimpleName() + "." + field.name()));
        }
        more.forEach((name, value) -> node.set(name, this.value(value, name)));

        if (type.isNameFirst()) node.put(CLASS, type.name());
        node.put(STRATEGY, OBJECT);
        if (!type.isNameFirst()) node.put(CLASS, type.name());
        return node;
    }

    private JsonNode value(Object value, String where) {
        return switch (value) {
            case null -> NODES.nullNode();
            case List<?> list -> this.list(list, where);
            case Map<?, ?> map -> this.map(map, where);
            default -> this.single(value, where);
        };
    }

    private JsonNode single(Object value, String where) {
        return switch (value) {
            case String text -> NODES.textNode(text);
            case UUID id -> NODES.textNode(id.toString());
            case Enum<?> constant -> NODES.textNode(constant.name());
            case Integer number -> NODES.numberNode(number.intValue());
            case Long number -> NODES.numberNode(number.longValue());
            case Double number -> NODES.numberNode(number.doubleValue());
            case Boolean flag -> NODES.booleanNode(flag);
            case Record object -> this.object(object, Map.of());
            case null -> throw new SerialException("%s cannot be written: it holds nothing where a value is needed".formatted(where));
            default -> throw new SerialException("%s cannot be written: it holds a %s".formatted(where, value.getClass().getName()));
        };
    }

    private ObjectNode list(List<?> list, String where) {
        ArrayNode values = NODES.arrayNode();
        list.forEach(value -> values.add(this.single(value, where)));

        ObjectNode node = NODES.objectNode();
        String className = containerName(list, "java.util.ArrayList");
        if (list.isEmpty()) {
            node.put("valueType", "null");
            node.set("values", values);
            node.put(STRATEGY, LIST);
            return node.put(CLASS, className);
        }
        node.put(STRATEGY, LIST);
        node.put(CLASS, className);
        return node.set("values", values);
    }

    /** Core 2 only carries whole numbers in a map: it writes texts and flags as nothing, and fails on objects. */
    private ObjectNode map(Map<?, ?> map, String where) {
        ObjectNode values = NODES.objectNode();
        map.forEach((key, value) -> {
            if (!(key instanceof String name) || !(value instanceof Integer number))
                throw new SerialException("%s cannot be written: Core 2 loses a map that is not a Map<String, Integer>. Use a List of records"
                        .formatted(where));
            values.put(name, number);
        });

        ObjectNode node = NODES.objectNode();
        node.put("keyType", String.class.getName());
        node.put("valueType", (map.isEmpty() ? String.class : Integer.class).getName());
        node.set("values", values);
        node.put(STRATEGY, MAP);
        return node.put(CLASS, containerName(map, "java.util.LinkedHashMap"));
    }

    /** Core 2 loads the container's class by its name, and reads an empty list when it does not have it. */
    private static String containerName(Object container, String otherwise) {
        String name = container.getClass().getName();
        return name.startsWith("java.") ? name : otherwise;
    }
}
