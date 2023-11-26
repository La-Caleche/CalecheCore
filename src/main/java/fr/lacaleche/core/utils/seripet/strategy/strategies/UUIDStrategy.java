package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.logger.Logger;
import org.joor.Reflect;

import java.util.UUID;

public class UUIDStrategy extends AbstractStrategy<UUID> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(UUID.class);
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        node.put(field, ((UUID) value).toString());
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add(((UUID) value).toString());
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        reflect.set(fieldName, UUID.fromString(jsonNode.asText()));
    }

}
