package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeType;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.IDeserializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import org.objenesis.instantiator.ObjectInstantiator;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DeserializerImpl implements IDeserializer {

    private final SeripetStrategyFactory strategyFactory;

    public DeserializerImpl() {
        this.strategyFactory = CoreSerializer.get().getFactory();
    }

    @Override
    public <T> DeserializedResult<T> deserialize(JsonNode jsonNode) {
        try {
            T result = this.processNode(jsonNode);
            return new DeserializedResultImpl<>(result);
        } catch (DeserializationException exception) {
            Logger.info("Unable to deserialize %s", jsonNode.toString());
            return new DeserializedResultImpl<>(exception);
        }
    }

    @Override
    public <T> T processNode(JsonNode jsonNode) throws DeserializationException {
        if (jsonNode == null) return null;
        if (!jsonNode.has("__strategy") || !jsonNode.has("__class"))
            throw new DeserializationException("Trying to deserialize a node without __strategy or __class");

        SeripetStrategy<?> strategy = this.strategyFactory.getStrategies().stream()
                .filter(seripetStrategy -> seripetStrategy.getClass().getName().equals(jsonNode.get("__strategy").asText())).findFirst()
                .orElse(this.strategyFactory.getDefaultStrategy());

        return (T) strategy.deserialize(jsonNode);
    }



}
