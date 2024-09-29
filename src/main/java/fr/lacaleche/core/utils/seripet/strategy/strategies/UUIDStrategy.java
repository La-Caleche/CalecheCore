package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.TextNode;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.Seripet;
import org.joor.Reflect;

import java.util.UUID;

public class UUIDStrategy extends AbstractStrategy<TextNode, UUID> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(UUID.class);
    }

    @Override
    public boolean canBeDeserialized(JsonNode jsonNode) {
        if (!jsonNode.isTextual()) return false;
        try {
            UUID.fromString(jsonNode.asText());
        } catch (IllegalArgumentException ignored) {
            return false;
        }
        return true;
    }

    @Override
    public TextNode serialize(Object value) {
        return new TextNode(value.toString());
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add(value.toString());
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        try {
            reflect.set(fieldName, UUID.fromString(jsonNode.asText()));
        } catch (IllegalArgumentException ignored) {
            Seripet.debug(Source.at("UUIDStrategy"), "The UUID is not valid : %s", jsonNode.asText());
        }
    }

    @Override
    public UUID deserialize(JsonNode jsonNode) {
        return UUID.fromString(jsonNode.asText());
    }
}
