package fr.lacaleche.core.utils.seripet.strategy.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.joor.Reflect;

public interface SeripetStrategy<S extends BaseJsonNode, T> {

    boolean supports(Class<?> clazz);

    void serialize(String field, Object value, ObjectNode node);

    S serialize(Object value);

    void insert(Object value, ArrayNode node);

    void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode);

    T deserialize(JsonNode jsonNode);

    boolean canBeDeserialized(JsonNode jsonNode);

}
