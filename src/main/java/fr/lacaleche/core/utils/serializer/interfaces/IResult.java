package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.gson.JsonObject;

public interface IResult {
    
    public String get();
    
    public void log();
    
    public JsonObject getJsonObject();
    
    public ObjectMapper getObjectMapper();
    
    public JsonNode getNode() throws JsonProcessingException;
    
}
