package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.lang.reflect.Field;

public class BooleanStrategy extends AbstractStrategy<Boolean> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(Boolean.class) || clazz.equals(boolean.class);
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        node.put(field, (Boolean) value);
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add((Boolean) value);
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, jsonNode.asBoolean());
    }

}
