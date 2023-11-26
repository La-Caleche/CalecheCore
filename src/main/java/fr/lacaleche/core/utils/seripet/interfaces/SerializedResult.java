package fr.lacaleche.core.utils.seripet.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.exceptions.SerializationException;

public interface SerializedResult {
    
    String getPretty();

    String get();
    
    void log();

    JsonNode getJsonNode();
    
    ObjectMapper getObjectMapper();

    boolean succeeded();

    boolean failed();

    SerializationException getException();
    
}
