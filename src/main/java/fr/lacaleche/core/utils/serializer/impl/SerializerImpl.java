package fr.lacaleche.core.utils.serializer.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.Logger;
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
    
    private final Object  objectToSerialize;
    private final IParser jsonParser;
    private final IParser objectParser;
    
    public SerializerImpl(Object objectToSerialize) {
        this.objectToSerialize = objectToSerialize;
        this.jsonParser = new JsonParser(this);
        this.objectParser = new ObjectParser(this);
    }
    
    @Override
    public IResult serialize() {
        return new ResultImpl(this.processObject(this.getObject()));
    }
    
    @Override
    public Object getObject() {
        return this.objectToSerialize;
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
    public JsonNode processObject(Object object) {
        final ObjectMapper mapper = new ObjectMapper();

        Serializer serializer = this.getSerializerAnnotation(object.getClass());
        if (serializer == null) return null;

        ObjectNode objectNode      = mapper.createObjectNode();
        List<String> vars          = Arrays.asList(serializer.variables());
        String       formattedJson = "";

        vars.forEach(var -> {
            String[] subVarsSplitted = var.split("\\.");
            String currentVar = subVarsSplitted[0];
            Object   result   = this.getObjectParser().parse(subVarsSplitted, object, 0);

            this.getJsonParser().parse(result, currentVar, objectNode);
        });

        return objectNode;
    }

    private Serializer getSerializerAnnotation(Class<?> clazz) {
        Serializer serializer = clazz.getAnnotation(Serializer.class);
        if (serializer == null && clazz.getSuperclass() != null) return this.getSerializerAnnotation(clazz.getSuperclass());
        return serializer;
    }

}
