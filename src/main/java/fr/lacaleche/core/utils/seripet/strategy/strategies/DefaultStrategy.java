package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.None;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.exceptions.SerializationException;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import org.objenesis.instantiator.ObjectInstantiator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class DefaultStrategy<T> extends AbstractStrategy<T> {

    @Override
    public boolean supports(Class<?> clazz) {
        return true;
    }

    @Override
    public void insert(Object value, ArrayNode node) {}

    @Override
    public ObjectNode serialize(Object object) {
        final ObjectMapper mapper = new ObjectMapper();

        List<Serializer> serializers = this.getSerializers(object.getClass());
        if (serializers.isEmpty()) return null;

        ObjectNode objectNode = mapper.createObjectNode();
        Reflect reflect = Reflect.on(object);
        List<String> vars = serializers.stream()
                .flatMap(anno -> Arrays.stream(anno.variables()))
                .toList();

        if (vars.isEmpty()) throw new SerializationException("Their is no variables defined in your serializers for " + object.getClass().getName());

        vars.forEach(var -> {
            String fieldName = Iterables.get(Splitter.on('.').split(var), 0);
            Object fieldValue = reflect.fields().containsKey(fieldName) ? reflect.field(fieldName).get() : reflect.call(fieldName).get();

            if (fieldValue == null) {
                objectNode.set(fieldName, null);
                return;
            }

            SeripetStrategy<?> strategy = this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(fieldValue.getClass())).findFirst().orElse(null);
            Logger.customDebugWCheck("Strategy for %s is %s (%s)", fieldName, strategy == null ? "null" : strategy.getClass().getName(), fieldValue.getClass().getName());
            if (strategy == null) {
                objectNode.set(fieldName, this.serialize(fieldValue));
                return;
            }

            ObjectNode serializedValue = strategy.serialize(fieldValue);
            if (serializedValue == null) {
                strategy.serialize(fieldName, fieldValue, objectNode);
                return;
            }

            serializedValue.put("__strategy", strategy.getClass().getName());
            serializedValue.put("__class", fieldValue.getClass().getName());
            objectNode.set(fieldName, serializedValue);
        });

        serializers.stream().filter(se -> se.as() != None.class).findFirst().ifPresent(serializer -> objectNode.put("__class", serializer.as().getName()));

        return objectNode;
    }

    @Override
    public T deserialize(JsonNode jsonNode) {
        if (jsonNode == null) return null;

        Class<T> tClazz = getClazz(jsonNode);
        if (tClazz == null) return null;

        return this.deserialize(jsonNode, tClazz);
    }

    private <S> S deserialize(JsonNode jsonNode, Class<S> tClazz) {
        StringStrategy stringStrategy = (StringStrategy) this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(String.class)).findFirst().orElse(null);
        Objenesis objenesis = new ObjenesisStd();

        if (this.getStrategyFactory().getInterfacedMapping().containsKey(tClazz)) {
            SeripetStrategy<?> strategy = this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(tClazz)).findFirst().orElse(null);
            if (strategy == null) return null;
            return (S) strategy.deserialize(jsonNode);
        } else if (jsonNode.has("__strategy")) {
            SeripetStrategy<?> strategy = this.getStrategyFactory().getStrategies().stream()
                    .filter(seripetStrategy -> seripetStrategy.getClass().getName().equals(jsonNode.get("__strategy").asText())).findFirst()
                    .orElse(this.getStrategyFactory().getDefaultStrategy());
            if (strategy == null) throw new DeserializationException("Unable to find strategy " + jsonNode.get("__strategy").asText() + " " + jsonNode.toString());
            if (strategy.getClass() != this.getClass())
                return (S) strategy.deserialize(jsonNode);
        }

        ObjectInstantiator<S> instantiator = objenesis.getInstantiatorOf(tClazz);
        S objectOutput = instantiator.newInstance();
        if (objectOutput == null) throw new DeserializationException("Unable to create instance of " + tClazz.getName());

        Reflect reflect = Reflect.on(objectOutput);

        jsonNode.fieldNames().forEachRemaining(fieldName -> {
            if (fieldName.startsWith("__")) return ;
            JsonNodeType nodeType = jsonNode.get(fieldName).getNodeType();
            if (!reflect.fields().containsKey(fieldName)) {
                if (this.methodExists(objectOutput, fieldName)) return;
                throw new DeserializationException("Their is no field called " + fieldName + " in " + tClazz.getName());
            }

            Reflect field = reflect.field(fieldName);
            if (field == null) throw new DeserializationException("Unable to find field " + fieldName + " in " + tClazz.getName());

            if (nodeType == JsonNodeType.OBJECT) {
                Object subObject = this.deserialize(jsonNode.get(fieldName), field.type());
                if (subObject == null) return;

                reflect.set(fieldName, subObject);
            } else {
                SeripetStrategy<?> strategy = this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(field.type())).findFirst().orElse(stringStrategy);
                if (strategy == null)
                    return;

                strategy.deserialize(reflect, fieldName, jsonNode.get(fieldName));
            }
        });

        return objectOutput;
    }

    private Class<T> getClazz(JsonNode jsonNode) {
        try {
            return (Class<T>) this.getStrategyFactory().getClass(jsonNode.get("__class").asText());
        } catch (ClassNotFoundException exception) {
            Logger.customDebugWCheck("Unable to find class %s for %s", jsonNode.get("__class").asText(), jsonNode.toString());
        }
        return null;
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
