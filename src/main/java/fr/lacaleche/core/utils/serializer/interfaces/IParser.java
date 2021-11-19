package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonObject;

public interface IParser {
    
    public ISerializer getSerializer();
    
    public Object parse(Object result, String var, JsonObject jsonObject) throws JsonProcessingException;

    public Object parse(String[] vars, Object object, int index) throws JsonProcessingException;
    
    
}
