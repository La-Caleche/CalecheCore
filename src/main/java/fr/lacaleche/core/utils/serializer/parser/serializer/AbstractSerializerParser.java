package fr.lacaleche.core.utils.serializer.parser.serializer;

import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.serializer.interfaces.SerializerParser;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;

public abstract class AbstractSerializerParser implements SerializerParser {
    
    private final ISerializer serializer;
    
    public AbstractSerializerParser(ISerializer serializer) {
        this.serializer = serializer;
    }
    
    @Override
    public ISerializer getSerializer() {
        return serializer;
    }

    @Override
    public Object parse(Object result, String field, ObjectNode objectNode) {
        return null;
    }

    @Override
    public Object parse(String[] vars, Object object, int index) {
        return null;
    }

}
