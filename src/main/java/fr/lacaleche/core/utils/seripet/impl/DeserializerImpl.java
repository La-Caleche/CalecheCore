package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.IDeserializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import org.objenesis.instantiator.ObjectInstantiator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DeserializerImpl implements IDeserializer {

    private final SeripetStrategyFactory factory;

    public DeserializerImpl() {
        this.factory = CoreSerializer.get().getFactory();
    }

    @Override
    public <T> DeserializedResult<T> deserialize(JsonNode jsonNode, Class<T> clazz) {
        try {
            return new DeserializedResultImpl<>(this.processNode(jsonNode, clazz));
        } catch (DeserializationException exception) {
            return new DeserializedResultImpl<>(exception);
        }
    }

    @Override
    public <T> T processNode(JsonNode jsonNode, Class<T> tClazz) throws DeserializationException {
        if (jsonNode == null) return null;

        Objenesis objenesis = new ObjenesisStd();

        if (this.factory.getInterfacedMapping().containsKey(tClazz)) {
            SeripetStrategy<?> strategy = this.factory.getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(tClazz)).findFirst().orElse(null);
            if (strategy == null) return null;
            return (T) strategy.deserialize(jsonNode);
        }

        ObjectInstantiator<T> instantiator = objenesis.getInstantiatorOf(tClazz);
        T objectOutput = instantiator.newInstance();
        if (objectOutput == null) throw new DeserializationException("Unable to create instance of " + tClazz.getName());

        Reflect reflect = Reflect.on(objectOutput);

        jsonNode.fieldNames().forEachRemaining(fieldName -> {
            JsonNodeType nodeType = jsonNode.get(fieldName).getNodeType();
            if (!reflect.fields().containsKey(fieldName)) {
                if (!this.methodExists(objectOutput, fieldName)) throw new DeserializationException("Their is no field called " + fieldName + " in " + tClazz.getName());
                return;
            }

            Reflect field = reflect.field(fieldName);
            if (field == null) throw new DeserializationException("Unable to find field " + fieldName + " in " + tClazz.getName());

            if (nodeType == JsonNodeType.OBJECT) {
                Object subObject = this.processNode(jsonNode.get(fieldName), field.type());
                if (subObject == null) return;

                reflect.set(fieldName, subObject);
            } else {
                SeripetStrategy<?> strategy = this.factory.getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(field.type())).findFirst().orElse(null);
                if (strategy == null) return;

                strategy.deserialize(reflect, fieldName, jsonNode.get(fieldName));
            }
        });

        return objectOutput;
    }

    private <T> Field getField(T t, String name) {
        try {
            Arrays.stream(t.getClass().getDeclaredFields()).forEach(field -> {
                Logger.info("Found field " + field.getName() + " in " + t.getClass().getName());
            });
            return t.getClass().getDeclaredField(name);
        } catch (NoSuchFieldException exception) {
            return null;
        }
    }

    private boolean methodExists(Object object, String name) {
        Class<?> t = object.getClass();
        boolean result = false;

        do {
            result = Arrays.stream(t.getDeclaredMethods()).anyMatch(method -> method.getName().equals(name));
            t = t.getSuperclass();
        } while (!result && t != null && t != Object.class);

        return result;
    }

}
