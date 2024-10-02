package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.TextNode;
import org.joor.Reflect;

public class StringStrategy extends AbstractStrategy<TextNode, String> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(String.class);
    }

    @Override
    public boolean canBeDeserialized(JsonNode jsonNode) {
        return jsonNode.isTextual();
    }

    @Override
    public TextNode serialize(Object value) {
        return new TextNode((String) value);
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add((String) value);
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, jsonNode.asText());
    }

    @Override
    public String deserialize(JsonNode jsonNode) {
        return jsonNode.asText();
    }
}
