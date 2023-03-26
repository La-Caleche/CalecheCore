package fr.lacaleche.core.utils.serializer.parser.deserializer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.serializer.interfaces.DeserializerParser;
import fr.lacaleche.core.utils.serializer.interfaces.IDeserializer;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;
import fr.lacaleche.core.utils.serializer.interfaces.SerializerParser;
import org.joor.Reflect;

public abstract class AbstractDeserializerParser<T> implements DeserializerParser<T> {
    
    private final IDeserializer<T> deserializer;
    
    public AbstractDeserializerParser(IDeserializer<T> deserializer) {
        this.deserializer = deserializer;
    }

    @Override
    public IDeserializer<T> getDeserializer() {
        return this.deserializer;
    }

    @Override
    public void parse(T t, Reflect reflect, String field, JsonNode jsonNode) {}
}
