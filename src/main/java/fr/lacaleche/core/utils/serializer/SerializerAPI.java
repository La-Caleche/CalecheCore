package fr.lacaleche.core.utils.serializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.serializer.impl.DeserializerImpl;
import fr.lacaleche.core.utils.serializer.impl.SerializerImpl;
import fr.lacaleche.core.utils.serializer.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.serializer.interfaces.SerializerResult;

public class SerializerAPI implements CoreSerializer {
    
    private static CoreSerializer instance;
    
    public SerializerAPI() {
        instance = this;
    }
    
    public static CoreSerializer getInstance() {
        if (instance == null) return new SerializerAPI();
        return instance;
    }
    
    @Override
    public SerializerResult serialize(Object object) {
        return new SerializerImpl(object).serialize();
    }

    @Override
    public <T> T deserialize(String json, Class<T> clazz) {
        try {
            JsonNode node = new ObjectMapper().readValue(json, JsonNode.class);
            return new DeserializerImpl<>(node, clazz).deserialize();
        } catch (JsonProcessingException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
            return null;
        }
    }
}
