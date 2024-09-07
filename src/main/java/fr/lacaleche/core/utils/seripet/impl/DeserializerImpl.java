package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.IDeserializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;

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
    public DeserializedResultImpl<Class<?>> deserializeClass(JsonNode jsonNode) throws DeserializationException {
        return new DeserializedResultImpl<>(this.getClassFromNode(jsonNode));
    }

    @Override
    public <T> T processNode(JsonNode jsonNode) throws DeserializationException {
        if (jsonNode == null) return null;
        if (!jsonNode.has("__strategy") || !jsonNode.has("__class"))
            throw new DeserializationException("Trying to deserialize a node without __strategy or __class");

        SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.strategyFactory.getStrategies().stream()
                .filter(seripetStrategy -> seripetStrategy.getClass().getName().equals(jsonNode.get("__strategy").asText())).findFirst()
                .orElse(this.strategyFactory.getDefaultStrategy());

        return (T) strategy.deserialize(jsonNode);
    }

    private Class<?> getClassFromNode(JsonNode jsonNode) throws DeserializationException {
        if (jsonNode == null) return null;
        if (!jsonNode.has("__class"))
            throw new DeserializationException("Trying to deserialize a node without __class");

        try {
            return Class.forName(jsonNode.get("__class").asText());
        } catch (ClassNotFoundException exception) {
            throw new DeserializationException("Failed to get class from node", exception);
        }
    }

}
