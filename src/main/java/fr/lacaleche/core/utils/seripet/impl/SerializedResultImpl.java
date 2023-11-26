package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.exceptions.SerializationException;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;

import java.util.Arrays;
import java.util.stream.Collectors;

public class SerializedResultImpl implements SerializedResult {
    
    private final JsonNode jsonNode;
    private final ObjectMapper objectMapper;
    private SerializationException exception;
    private boolean success;

    
    public SerializedResultImpl(JsonNode jsonNode) {
        this.jsonNode = jsonNode;
        this.objectMapper = new ObjectMapper();
        this.success = jsonNode != null;
    }

    public SerializedResultImpl(SerializationException exception) {
        this.jsonNode = null;
        this.objectMapper = null;
        this.success = false;
        this.exception = exception;
    }
    
    @Override
    public String get() {
        try {
            return this.getObjectMapper().writeValueAsString(this.getJsonNode());
        } catch (JsonProcessingException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
            return null;
        }
    }

    @Override
    public String getPretty() {
        try {
            return this.getObjectMapper().writerWithDefaultPrettyPrinter().writeValueAsString(this.getJsonNode());
        } catch (JsonProcessingException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
            return null;
        }
    }

    @Override
    public void log() {
        Arrays.stream(this.getPretty().split("\n")).toList().forEach(Logger::info);
    }
    
    @Override
    public JsonNode getJsonNode() {
        return jsonNode;
    }
    
    @Override
    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    @Override
    public boolean succeeded() {
        return success;
    }

    @Override
    public boolean failed() {
        return !success;
    }

    @Override
    public SerializationException getException() {
        return exception;
    }
}
