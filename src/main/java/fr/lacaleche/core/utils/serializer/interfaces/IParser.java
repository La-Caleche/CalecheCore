package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public interface IParser {
    
    ISerializer getSerializer();

    Object parse(Object result, String field, ObjectNode objectNode);

    Object parse(String[] vars, Object object, int index);
    
    
}
