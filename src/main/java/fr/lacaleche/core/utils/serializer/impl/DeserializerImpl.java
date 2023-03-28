package fr.lacaleche.core.utils.serializer.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.serializer.interfaces.DeserializerParser;
import fr.lacaleche.core.utils.serializer.interfaces.IDeserializer;
import fr.lacaleche.core.utils.serializer.parser.deserializer.JsonDeserializerParser;
import fr.lacaleche.core.utils.serializer.parser.deserializer.ObjectDeserializerParser;
import org.joor.Reflect;
import org.joor.ReflectException;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import org.objenesis.instantiator.ObjectInstantiator;

import java.lang.reflect.Field;
import java.lang.reflect.InaccessibleObjectException;
import java.util.Map;

public class DeserializerImpl<T> implements IDeserializer<T> {

    private final JsonNode jsonNode;
    private final Class<T> clazz;

    private final JsonDeserializerParser<T> jsonDeserializerParser;
    private final ObjectDeserializerParser<T> objectDeserializerParser;

    public DeserializerImpl(JsonNode jsonNode, Class<T> clazz) {
        this.jsonNode = jsonNode;
        this.clazz = clazz;

        this.jsonDeserializerParser = new JsonDeserializerParser<>(this);
        this.objectDeserializerParser = new ObjectDeserializerParser<>(this);
    }

    @Override
    public JsonNode getJsonNode() {
        return jsonNode;
    }

    @Override
    public T deserialize() {
        Logger.info("Deserialize: " + this.clazz.getName());
        Objenesis objenesis = new ObjenesisStd();
        Class<T> clazz = (Class<T>) this.objectDeserializerParser.getClazzFrom(this.clazz);
        T t = objenesis.newInstance(clazz);
        if (t == null) return null;

        Reflect reflect = Reflect.on(t);

        if (this.objectDeserializerParser.canBeParsed(this.clazz)) {
            this.objectDeserializerParser.parse(t, reflect, null, this.jsonNode);
            return t;
        }

        this.jsonNode.fieldNames().forEachRemaining(s -> {
            Map<String, Reflect> fields = null;
            try {
                fields = reflect.fields();
            } catch (ReflectException ignored) {}

            if (fields != null && fields.containsKey(s)) {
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
