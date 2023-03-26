package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.databind.JsonNode;

public interface ISerializer {
    
    Object getObject();
    
    SerializerResult serialize();
    SerializerParser getJsonParser();
    
    SerializerParser getObjectParser();
    
    JsonNode processObject(Object object);
    
}
