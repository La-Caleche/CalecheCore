package fr.lacaleche.core.utils.serializer.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.google.gson.JsonObject;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.serializer.interfaces.IResult;

import java.util.Arrays;
import java.util.stream.Collectors;

public class ResultImpl implements IResult {
    
    private final JsonObject jsonObject;
    private final ObjectMapper objectMapper;
    
    public ResultImpl(JsonObject jsonObject) {
        this.jsonObject = jsonObject;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.configure(SerializationFeature.INDENT_OUTPUT, true);
    }
    
    @Override
    public String get() {
        try {
            return this.getObjectMapper().writeValueAsString(this.getNode());
        } catch (JsonProcessingException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
            return null;
        }
    }
    
    @Override
    public void log() {
        Arrays.stream(this.get().split("\n")).collect(Collectors.toList()).forEach(Logger::info);
    }
    
    @Override
    public JsonObject getJsonObject() {
        return jsonObject;
    }
    
    @Override
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }
    
    @Override
    public JsonNode getNode() throws JsonProcessingException {
        return this.getObjectMapper().readTree(this.getJsonObject().toString());
    }
}
