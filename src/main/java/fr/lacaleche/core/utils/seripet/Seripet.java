package fr.lacaleche.core.utils.seripet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.DebugFlag;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.seripet.impl.DeserializerImpl;
import fr.lacaleche.core.utils.seripet.impl.SerializerImpl;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;

public class Seripet implements CoreSerializer {

    private final SerializerImpl serializer;
    private final DeserializerImpl deserializer;
    private final SeripetStrategyFactory strategyFactory;
    private final TypeConverterFactory typeConverterFactory;
    
    public Seripet() {
        this.strategyFactory = new SeripetStrategyFactory();
        this.typeConverterFactory = new TypeConverterFactory();

        this.serializer = new SerializerImpl(this);
        this.deserializer = new DeserializerImpl(this);
    }
    
    public static CoreSerializer getInstance() {
        return SerializerSingletonHelper.INSTANCE;
    }
    
    @Override
    public SerializedResult serialize(Object object) {
        return this.serializer.serialize(object);
    }

    @Override
    public <T> DeserializedResult<T> deserialize(String json) {
        return this.deserializer.deserialize(this.toJson(json));
    }

    @Override
    public DeserializedResult<Class<?>> deserializeClass(String json) {
        return this.deserializer.deserializeClass(this.toJson(json));
    }

    @Override
    public JsonNode toJson(String json) {
        if (json.isBlank()) return null;
        try {
            return new ObjectMapper().readValue(json, JsonNode.class);
        } catch (JsonProcessingException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
            return null;
        }
    }

    @Override
    public SeripetStrategyFactory getFactory() {
        return strategyFactory;
    }

    @Override
    public TypeConverterFactory getTypeConverterFactory() {
        return typeConverterFactory;
    }

    public static void debug(Source source, String message, Object... args) {
        if (!Core.get().conf().debugFlagEnabled(DebugFlag.SERIPET)) return ;
        Logger.debugDev(source, message, args);
    }

    private static class SerializerSingletonHelper {
        private static final CoreSerializer INSTANCE = new Seripet();
    }

}
