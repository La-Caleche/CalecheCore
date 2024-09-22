package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.None;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.exceptions.SerializationException;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import org.objenesis.instantiator.ObjectInstantiator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class DefaultStrategy<S extends BaseJsonNode, T> extends AbstractStrategy<S, T> {

    @Override
    public boolean supports(Class<?> clazz) {
        return true;
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        SerializedResult result = CoreSerializer.get().serialize(value);
        if (result.failed()) return;
        node.add(result.getJsonNode());
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        node.set(field, this.serialize(value));
    }

    @Override
    public S serialize(Object object) {
        final ObjectMapper mapper = new ObjectMapper();

        List<Serializer> serializers = this.getSerializers(object.getClass());
        if (serializers.isEmpty()) return null;

        ObjectNode returnNode = mapper.createObjectNode();
        Reflect reflect = Reflect.on(object);
        List<String> vars = serializers.stream()
                .flatMap(anno -> Arrays.stream(anno.variables()))
                .toList();

        if (vars.isEmpty()) throw new SerializationException("Their is no variables defined in your serializers for " + object.getClass().getName());

        vars.forEach(var -> {
            Iterable<String> splitter = Splitter.on('.').split(var);
            String fieldName = Iterables.get(splitter, 0);
            Object fieldValue = reflect.fields().containsKey(fieldName) ? reflect.field(fieldName).get() : reflect.call(fieldName).get();

            if (fieldValue == null) {
                returnNode.set(fieldName, null);
                return;
            }

            if (Iterables.size(splitter) > 1) {
                RecursedValueStrategy recursedValueStrategy = this.getStrategyFactory().getStrategy(RecursedValueStrategy.class);
                returnNode.set(fieldName, recursedValueStrategy.serialize(new Pair<>(var.substring(fieldName.length() + 1), fieldValue)));
                return;
            }

            SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(fieldValue.getClass())).findFirst().orElse(null);
            Seripet.debug(Source.at("DefaultStrategy:Serialize"), "Strategy for %s is %s (%s)", fieldName, strategy == null ? "null" : strategy.getClass().getName(), fieldValue.getClass().getName());
            if (strategy == null) {
                returnNode.set(fieldName, this.serialize(fieldValue));
                return;
            }

            BaseJsonNode serializedValue = strategy.serialize(fieldValue);
            if (serializedValue == null) {
                strategy.serialize(fieldName, fieldValue, returnNode);
                return;
            }

            if (serializedValue instanceof ObjectNode objectNode) {
                objectNode.put("__strategy", strategy.getClass().getName());
                objectNode.put("__class", fieldValue.getClass().getName());
            }

            returnNode.set(fieldName, serializedValue);
        });

        serializers.stream().filter(se -> se.as() != None.class).findFirst().ifPresent(serializer -> returnNode.put("__class", serializer.as().getName()));

        return (S) returnNode;
    }

    @Override
    public T deserialize(JsonNode jsonNode) {
        if (jsonNode == null) return null;
        Class<T> tClazz = (Class<T>) getClazz(jsonNode);
        if (tClazz == null) return null;
        return this.deserialize(jsonNode, tClazz);
    }

    private <U> U deserializeWithAsOrDefault(JsonNode jsonNode, Class<U> defaultTClazz) {
        Class<U> tClazz = (Class<U>) getClazz(jsonNode);
        if (tClazz == null) tClazz = defaultTClazz;
        return this.deserialize(jsonNode, tClazz);
    }

    private <U> U deserialize(JsonNode jsonNode, Class<U> tClazz) {
        Seripet.debug(Source.at("DefaultStrategy:Deserialize"), "Deserializing %s", tClazz.getName());
        StringStrategy stringStrategy = (StringStrategy) this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(String.class)).findFirst().orElse(null);
        Objenesis objenesis = new ObjenesisStd();

        if (this.getStrategyFactory().getInterfacedMapping().containsKey(tClazz)) {
            SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(tClazz)).findFirst().orElse(null);
            if (strategy == null) return null;
            return (U) strategy.deserialize(jsonNode);
        } else if (jsonNode.has("__strategy")) {
            SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.getStrategyFactory().getStrategies().stream()
                    .filter(seripetStrategy -> seripetStrategy.getClass().getName().equals(jsonNode.get("__strategy").asText())).findFirst()
                    .orElse(this.getStrategyFactory().getDefaultStrategy());
            if (strategy == null) throw new DeserializationException("Unable to find strategy " + jsonNode.get("__strategy").asText() + " " + jsonNode.toString());
            if (strategy.getClass() != this.getClass()) {
                return (U) strategy.deserialize(jsonNode);
            }
        }

        ObjectInstantiator<U> instantiator = objenesis.getInstantiatorOf(tClazz);
        U objectOutput = instantiator.newInstance();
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
                Object subObject = this.deserializeWithAsOrDefault(jsonNode.get(fieldName), field.type());
                if (subObject == null) return;

                reflect.set(fieldName, subObject);
            } else {
                SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(field.type())).findFirst().orElse(stringStrategy);
                if (strategy == null)
                    return;

                strategy.deserialize(reflect, fieldName, jsonNode.get(fieldName));
            }
        });

        return objectOutput;
    }

    private boolean methodExists(Object object, String name) {
        Class<?> t = object.getClass();
        boolean result;

        do {
            result = Arrays.stream(t.getDeclaredMethods()).anyMatch(method -> method.getName().equals(name));
            t = t.getSuperclass();
        } while (!result && t != null && t != Object.class);

        return result;
    }

}
