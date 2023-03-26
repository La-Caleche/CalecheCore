package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public interface SerializerResult {
    
    String get();
    
    void log();

    JsonNode getJsonNode();
    
    ObjectMapper getObjectMapper();
    
}
