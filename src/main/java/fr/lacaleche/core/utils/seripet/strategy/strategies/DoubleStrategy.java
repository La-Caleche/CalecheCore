package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.lang.reflect.Field;

public class DoubleStrategy extends AbstractStrategy<DoubleNode, Double> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(Double.class) || clazz.equals(double.class);
    }

    @Override
    public DoubleNode serialize(Object value) {
        return new DoubleNode((Double) value);
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add((Double) value);
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, jsonNode.asDouble());
    }

    @Override
    public Double deserialize(JsonNode jsonNode) {
        return jsonNode.asDouble();
    }
}
