package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.fasterxml.jackson.databind.node.NumericNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.lang.reflect.Field;

public class IntegerStrategy extends AbstractStrategy<IntNode, Integer> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(Integer.class) || clazz.equals(int.class);
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        node.put(field, (Integer) value);
    }

    @Override
    public IntNode serialize(Object value) {
        return new IntNode((Integer) value);
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add((Integer) value);
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, jsonNode.asInt());
    }

    @Override
    public Integer deserialize(JsonNode jsonNode) {
        return jsonNode.asInt();
    }
}
