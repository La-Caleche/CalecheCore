package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import org.joor.Reflect;

public class BooleanStrategy extends AbstractStrategy<BooleanNode, Boolean> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(Boolean.class) || clazz.equals(boolean.class);
    }

    @Override
    public boolean canBeDeserialized(JsonNode jsonNode) {
        return jsonNode.isBoolean();
    }

    @Override
    public BooleanNode serialize(Object value) {
        return BooleanNode.valueOf((Boolean) value);
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add((Boolean) value);
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, jsonNode.asBoolean());
    }

    @Override
    public Boolean deserialize(JsonNode jsonNode) {
        return jsonNode.asBoolean();
    }

}
