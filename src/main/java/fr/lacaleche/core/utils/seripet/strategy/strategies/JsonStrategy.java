package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.joor.Reflect;

public class JsonStrategy extends AbstractStrategy<ObjectNode, JsonNode> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(JsonNode.class) || clazz.equals(ObjectNode.class);
    }

    @Override
    public boolean canBeDeserialized(JsonNode jsonNode) {
        return false;
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        node.set(field, (JsonNode) value);
    }

    @Override
    public ObjectNode serialize(Object value) {
        return (ObjectNode) value;
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add((JsonNode) value);
    }

    @Override
    public JsonNode deserialize(JsonNode jsonNode) {
        return jsonNode;
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, jsonNode);
    }

}
