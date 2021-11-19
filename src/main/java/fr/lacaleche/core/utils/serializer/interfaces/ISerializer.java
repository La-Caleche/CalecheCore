package fr.lacaleche.core.utils.serializer.interfaces;

import com.google.gson.JsonObject;

public interface ISerializer {
    
    public Object getObject();
    
    public IResult serialize();
    public IParser getJsonParser();
    
    public IParser getObjectParser();
    
    public JsonObject processObject(Object object);
    
}
