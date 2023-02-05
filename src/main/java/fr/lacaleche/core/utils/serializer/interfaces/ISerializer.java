package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public interface ISerializer {
    
    Object getObject();
    
    IResult serialize();
    IParser getJsonParser();
    
    IParser getObjectParser();
    
    JsonNode processObject(Object object);
    
}
