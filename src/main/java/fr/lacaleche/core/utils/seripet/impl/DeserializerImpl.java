package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import fr.lacaleche.core.utils.logger.Logger;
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

        SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.strategyFactory.getStrategies().stream()
                .filter(seripetStrategy -> {
                    final JsonNode strategyNode = jsonNode.get("__strategy");
                    return strategyNode != null && seripetStrategy.getClass().getName().equals(strategyNode.asText());
                }).findFirst()
                .orElse(this.searchStrategyFor(jsonNode));
        if (strategy == null) throw new DeserializationException("Unable to find a valid strategy to deserialize the node");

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

    private SeripetStrategy<? extends BaseJsonNode, ?> searchStrategyFor(JsonNode jsonNode) {
        return this.strategyFactory.getStrategies().stream()
                .filter(seripetStrategy -> seripetStrategy.canBeDeserialized(jsonNode)).findFirst().orElse(null);
    }

}
