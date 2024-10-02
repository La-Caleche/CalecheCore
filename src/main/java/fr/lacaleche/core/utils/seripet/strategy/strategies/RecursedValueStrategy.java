package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.exceptions.SerializationException;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.util.Map;

public class RecursedValueStrategy extends AbstractStrategy<ObjectNode, Map<String, ?>> {

    /**
     * We don't want this serialiser to be used using strategy factory,
     * and class matching, but only by direct call from DefaultStrategy
     */
    @Override
    public boolean supports(Class<?> clazz) {
        return false;
    }

    @Override
    public boolean canBeDeserialized(JsonNode jsonNode) {
        return false;
    }

    @Override
    public ObjectNode serialize(Object value) {
        if (!(value instanceof Pair)) return null;
        final ObjectMapper mapper = new ObjectMapper();
        ObjectNode returnNode = mapper.createObjectNode();

        final Pair<String, Object> pair = (Pair<String, Object>) value;
        final String subVariable = pair.getLeft();
        final Object object = pair.getRight();
        final Reflect reflect = Reflect.on(object);

        Iterable<String> splitter = Splitter.on('.').split(subVariable);
        String fieldName = Iterables.get(splitter, 0);
        Object fieldValue = reflect.fields().containsKey(fieldName) ? reflect.field(fieldName).get() : reflect.call(fieldName).get();

        if (Iterables.size(splitter) > 1) {
            returnNode.set(fieldName, this.serialize(new Pair<>(subVariable.substring(fieldName.length() + 1), fieldValue)));
            return returnNode;
        }

        SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.getStrategyFactory().getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(fieldValue.getClass())).findFirst().orElse(null);
        Seripet.debug(Source.at("RecursedValueStrategy:Serialize"), "Strategy for %s is %s (%s)", fieldName, strategy == null ? "null" : strategy.getClass().getName(), fieldValue.getClass().getName());
        if (strategy == null)
            throw new SerializationException("No strategy found for " + fieldValue.getClass().getName());

        BaseJsonNode serializedValue = strategy.serialize(fieldValue);
        if (serializedValue == null) {
            strategy.serialize(fieldName, fieldValue, returnNode);
            return returnNode;
        }

        if (serializedValue instanceof ObjectNode objectNode) {
            objectNode.put("__strategy", strategy.getClass().getName());
            objectNode.put("__class", fieldValue.getClass().getName());
        }

        returnNode.set(fieldName, serializedValue);

        return returnNode;
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        SerializedResult result = CoreSerializer.get().serialize(value);
        if (result.failed()) return;
        node.add(result.getJsonNode());
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
    }

    @Override
    public Map<String, ?> deserialize(JsonNode jsonNode) {
        return Map.of();
    }
}
