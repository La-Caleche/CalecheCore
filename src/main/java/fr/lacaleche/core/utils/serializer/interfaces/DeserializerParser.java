package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.joor.Reflect;

public interface DeserializerParser<T> {
    
    IDeserializer<T> getDeserializer();

    void parse(T t, Reflect reflect, String field, JsonNode jsonNode);

}
