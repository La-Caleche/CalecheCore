package fr.lacaleche.core.utils.serializer.parser.deserializer;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.serializer.impl.DeserializerImpl;
import fr.lacaleche.core.utils.serializer.interfaces.IDeserializer;
import org.joor.Reflect;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

public class ObjectDeserializerParser<T> extends AbstractDeserializerParser<T> {

    public ObjectDeserializerParser(IDeserializer<T> deserializer) {
        super(deserializer);
    }

    @Override
    public void parse(T t, Reflect reflect, String field, JsonNode jsonNode) {
        if (t instanceof Map) {
            try {
                Class<?> keyType = Class.forName(jsonNode.get("keyType").asText());
                Class<?> valueType = Class.forName(jsonNode.get("valueType").asText());

                Map<Object, Object> map = (Map<Object, Object>) t;

                JsonNode node = jsonNode.get("values");
                node.fieldNames().forEachRemaining(s -> map.put(this.castStringAs(keyType, s), this.getAs(valueType, node.get(s))));
            } catch (ClassNotFoundException ignored) {}
        }
    }

    public boolean canBeParsed(Class<?> clazz) {
        return clazz == Map.class;
    }

    public Class<?> getClazzFrom(Class<?> clazz) {
        if (clazz == Map.class) return HashMap.class;
        return clazz;
    }

    private Object getAs(Class<?> clazz, JsonNode jsonNode) {
        if (clazz == String.class) return jsonNode.asText();
        if (clazz == Integer.class) return jsonNode.asInt();
        if (clazz == Long.class) return jsonNode.asLong();
        if (clazz == Float.class) return jsonNode.asDouble();
        if (clazz == Double.class) return jsonNode.asDouble();
        if (clazz == Boolean.class) return jsonNode.asBoolean();
        return null;
    }

    private Object castStringAs(Class<?> clazz, String value) {
        if (clazz == String.class) return value;
        if (clazz == Integer.class) return Integer.parseInt(value);
        if (clazz == Long.class) return Long.parseLong(value);
        if (clazz == Float.class) return Float.parseFloat(value);
        if (clazz == Double.class) return Double.parseDouble(value);
        if (clazz == Boolean.class) return Boolean.parseBoolean(value);
        return null;
    }

}