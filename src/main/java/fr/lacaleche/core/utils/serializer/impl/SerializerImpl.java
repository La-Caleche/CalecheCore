package fr.lacaleche.core.utils.serializer.impl;

import com.google.gson.JsonObject;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.serializer.annotations.Serializer;
import fr.lacaleche.core.utils.serializer.interfaces.IParser;
import fr.lacaleche.core.utils.serializer.interfaces.IResult;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;
import fr.lacaleche.core.utils.serializer.parser.JsonParser;
import fr.lacaleche.core.utils.serializer.parser.ObjectParser;

import java.util.Arrays;
import java.util.List;

public class SerializerImpl implements ISerializer {
    
    private final Object  object;
    private final IParser jsonParser;
    private final IParser objectParser;
    
    public SerializerImpl(Object object) {
        this.object = object;
        this.jsonParser = new JsonParser(this);
        this.objectParser = new ObjectParser(this);
    }
    
    @Override
    public IResult serialize() {
        return new ResultImpl(this.processObject(this.getObject()));
    }
    
    @Override
    public Object getObject() {
        return this.object;
    }
    
    @Override
    public IParser getJsonParser() {
        return this.jsonParser;
    }
    
    @Override
    public IParser getObjectParser() {
        return this.objectParser;
    }
    
    @Override
    public JsonObject processObject(Object object) {
        if (object.getClass().isAnnotationPresent(Serializer.class)) {
            JsonObject   jsonObject    = new JsonObject();
            List<String> vars          = Arrays.asList(object.getClass().getAnnotation(Serializer.class).variables());
            String       formattedJson = "";
        
            vars.forEach(var -> {
                try {
                    String[] splitted = var.split("\\.");
                    Object   result   = this.getObjectParser().parse(splitted, object, 0);
                    getJsonParser().parse(result, splitted[0], jsonObject); // alouette gentil alouette
                } catch (Exception exception) {
                    SentryAPIImpl.getInstance().captureException(exception);
                }
            });
        
            return jsonObject;
        }
        return null;
    }
}
