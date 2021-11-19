package fr.lacaleche.core.utils.serializer.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.google.gson.JsonObject;
import fr.lacaleche.core.utils.serializer.interfaces.IParser;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;

public class DefaultParser implements IParser {
    
    private final ISerializer serializer;
    
    public DefaultParser(ISerializer serializer) {
        this.serializer = serializer;
    }
    
    @Override
    public ISerializer getSerializer() {
        return serializer;
    }
    
    @Override
    public Object parse(Object result, String var, JsonObject jsonObject) throws JsonProcessingException {
        return null;
    }
    
    @Override
    public Object parse(String[] vars, Object object, int index) throws JsonProcessingException {
        return null;
    }
}
