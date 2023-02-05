package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

public interface IResult {
    
    String get();
    
    void log();

    JsonNode getJsonNode();
    
    ObjectMapper getObjectMapper();
    
}
