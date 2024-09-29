package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.LongNode;
import org.joor.Reflect;

public class LongStrategy extends AbstractStrategy<LongNode, Long> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(Long.class) || clazz.equals(long.class);
    }

    @Override
    public boolean canBeDeserialized(JsonNode jsonNode) {
        return jsonNode.isLong();
    }

    @Override
    public LongNode serialize(Object value) {
        return new LongNode((Long) value);
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add((Long) value);
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, jsonNode.asLong());
    }

    @Override
    public Long deserialize(JsonNode jsonNode) {
        return jsonNode.asLong();
    }
}
