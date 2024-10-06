package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.google.common.collect.BiMap;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.ProtocolManager;
import fr.lacaleche.core.utils.redis.exceptions.BadPacketException;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.IDeserializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class DeserializerImpl implements IDeserializer {

    private final Seripet seripet;
    private final Map<String, Class<?>> cachedClasses;

    public DeserializerImpl(Seripet seripet) {
        this.seripet = seripet;
        this.cachedClasses = new HashMap<>();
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
    public DeserializedResult<Class<?>> deserializeClass(JsonNode jsonNode) {
        try {
            return new DeserializedResultImpl<>(this.getClassFromNode(jsonNode));
        } catch (DeserializationException exception) {
            Logger.info("Unable to deserialize class for %s", jsonNode.toString());
            return new DeserializedResultImpl<>(exception);
        }
    }

    @Override
    public <T> T processNode(JsonNode jsonNode) throws DeserializationException {
        if (jsonNode == null) return null;

        SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.seripet.getFactory().getStrategies().stream()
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

        final String clazz = jsonNode.get("__class").asText();
        if (this.cachedClasses.containsKey(clazz)) return this.cachedClasses.get(clazz);
        Class<?> result;

        try {
            result = Class.forName(clazz);
        } catch (ClassNotFoundException exception) {
            result = this.searchByPackets(jsonNode);
        }

        this.cachedClasses.put(clazz, result);
        return result;
    }

    private Class<?> searchByPackets(JsonNode jsonNode) {
        if (!jsonNode.has("id"))
            throw new DeserializationException("We can't find the class for this Json Node, and it doesn't seems to be a valid packet since it doesn't have an id");
        final ProtocolManager protocolManager = Core.get().getPacketManager().getProtocolManager();
        final String id = jsonNode.get("id").asText();

        if (protocolManager.packetRegistered(id)) {
            try {
                Class<?> packetClass = protocolManager.getPacketFor(id);
                this.cachedClasses.put(packetClass.getName(), packetClass);
                return packetClass;
            } catch (BadPacketException exception) {
                throw new DeserializationException("Unable to find the packet for the id " + id);
            }
        }

        final BiMap<String, Class<? extends PacketImpl>> packets = protocolManager.getPackets();
        return packets.values().stream().filter(clazz -> clazz.getSimpleName().equalsIgnoreCase(id)).findFirst().orElseThrow(
                () -> new DeserializationException("Unable to find the class for the id " + id)
        );
    }

    private SeripetStrategy<? extends BaseJsonNode, ?> searchStrategyFor(JsonNode jsonNode) {
        return this.seripet.getFactory().getStrategies().stream()
                .filter(seripetStrategy -> seripetStrategy.canBeDeserialized(jsonNode)).findFirst().orElse(null);
    }

}
