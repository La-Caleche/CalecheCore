package fr.lacaleche.core.utils.seripet.strategy.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.joor.Reflect;

import java.lang.reflect.Field;

public interface SeripetStrategy<T> {

    boolean supports(Class<?> clazz);

    void serialize(String field, Object value, ObjectNode node);

    ObjectNode serialize(Object value);

    void insert(Object value, ArrayNode node);

    void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode);

    T deserialize(JsonNode jsonNode);

}
