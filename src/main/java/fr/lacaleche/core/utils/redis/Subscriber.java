package fr.lacaleche.core.utils.redis;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.events.PacketReadEvent;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.io.BufferedWriter;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDateTime;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.APPEND;
import static java.nio.file.StandardOpenOption.CREATE;

public class Subscriber extends JedisPubSub {

    private Jedis jedis;

    @Override
    public void onMessage(String channel, String message) {
        if (Core.get().isDisabling()) throw new RuntimeException("Application is disabled. The subscriber should be closed.");
        this.logMessage(channel, message);

        JsonNode data = CoreSerializer.get().toJson(message);
        if (data == null) {
            Logger.error("Failed to convert message to JSON %s. Maybe we didn't receive a valid JSON message.", message);
            return;
        }

        try {
            if (!data.has("id")) {
                Logger.debugDev("Received a JSON message without an id. Ignoring. %s", message);
                return;
            }
            final String id = data.get("id").asText();
            if (!Core.get().getPacketManager().getProtocolManager().packetRegistered(id)) {
                Logger.debugDev("Received a packet with an id that is not registered %s", id);
                return;
            }

            DeserializedResult<Class<?>> packetClass = CoreSerializer.get().deserializeClass(message);
            if (packetClass.failed()) {
                SentryAPIImpl.getInstance().captureException(packetClass.getException());
                Logger.debugDev("Failed to deserialize packet class %s", message);
                return;
            } else {
                Class<?> clazz = packetClass.get();
                if (!PacketImpl.class.isAssignableFrom(clazz)) {
                    Logger.debugDev("Received a packet with a class that is not a packet %s", clazz);
                    return;
                }

                if (!Core.get().getPacketManager().getProtocolManager().packetRegistered((Class<? extends PacketImpl>) clazz)) {
                    Logger.debugDev("Received a packet with a class that is not registered %s", clazz);
                    return;
                }
            }

            DeserializedResult<? extends PacketImpl> deserialization = CoreSerializer.get().deserialize(message);
            if (deserialization.failed()) {
                SentryAPIImpl.getInstance().captureException(deserialization.getException());
                return;
            }

            new PacketReadEvent(deserialization.get(), data).call();
        } catch (Exception exception) {
            Logger.catchThrowable("Failed to deserialize packet %s", exception, message);
        }
    }

    private void logMessage(String channel, String message) {
        Logger.debugDev("Received message on channel %s (Logged in jedis.log)", channel);
        File jedisLog = new File("jedis.log");
        try (BufferedWriter writer = Files.newBufferedWriter(jedisLog.toPath(), UTF_8, CREATE, APPEND)) {
            writer.write(String.format("[%s] [%s] %s", LocalDateTime.now(), channel, message));
            writer.newLine();
        } catch (Exception exception) {
            Logger.catchThrowable("Failed to write message to jedis.log", exception);
        }
    }

    public void setJedis(Jedis jedis) {
        this.jedis = jedis;
    }

    public void close() {
        Logger.debugDev("Closing subscriber");
        if (jedis != null) {
            jedis.close();
            this.jedis = null;
        }
    }

}
