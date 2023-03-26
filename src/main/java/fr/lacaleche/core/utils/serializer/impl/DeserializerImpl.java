package fr.lacaleche.core.utils.serializer.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.serializer.interfaces.DeserializerParser;
import fr.lacaleche.core.utils.serializer.interfaces.IDeserializer;
import fr.lacaleche.core.utils.serializer.parser.deserializer.JsonDeserializerParser;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;

import java.lang.reflect.Field;

public class DeserializerImpl<T> implements IDeserializer<T> {

    private final JsonNode jsonNode;
    private final Class<T> clazz;

    private final DeserializerParser<T> jsonDeserializerParser;

    public DeserializerImpl(JsonNode jsonNode, Class<T> clazz) {
        this.jsonNode = jsonNode;
        this.clazz = clazz;

        this.jsonDeserializerParser = new JsonDeserializerParser(this);
    }

    @Override
    public JsonNode getJsonNode() {
        return jsonNode;
    }

    @Override
    public T deserialize() {
        Objenesis objenesis = new ObjenesisStd();
        T t = objenesis.newInstance(this.clazz);
        if (t == null) return null;

        Reflect reflect = Reflect.on(t);
        if (reflect == null) return null;

        this.jsonNode.fieldNames().forEachRemaining(s -> {
            if (reflect.fields().containsKey(s)) {
                JsonNodeType type = this.jsonNode.get(s).getNodeType();
                if (type == JsonNodeType.OBJECT) {
                    Field field = this.getField(t, s);
                    if (field != null) {
                        Object object = new DeserializerImpl<>(jsonNode.get(s), field.getType()).deserialize();
                        reflect.set(s, object);
                    }
                } else {
                    this.jsonDeserializerParser.parse(t, reflect, s, this.jsonNode.get(s));
                }
            }
        });

        return t;
    }

    private Field getField(T t, String name) {
        try {
            return t.getClass().getDeclaredField(name);
        } catch (NoSuchFieldException exception) {
            return null;
        }
    }

}
