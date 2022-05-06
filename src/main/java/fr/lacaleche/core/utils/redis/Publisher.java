package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.events.PacketWriteEvent;
import redis.clients.jedis.Jedis;

import java.util.logging.Level;
import java.util.logging.Logger;

public class Publisher {

    private final String channel;
    private JedisFactory jedisFactory;

    public Publisher(String channel, JedisFactory jedisFactory) {
        this.channel = channel;
        this.jedisFactory = jedisFactory;
    }

    public void publish(PacketImpl packet) {
        try {
            Jedis jedis = null;
            try {
                String data = packet.write();
                jedis = jedisFactory.getPool().getResource();
                PacketWriteEvent event = new PacketWriteEvent(packet);
                event.call();
                if (!event.isCancelled()) {
                    jedis.publish(channel, data);
                }
            } finally {
                if (jedis != null) {
                    jedis.close();
                }
            }
        } catch (Exception e) {
            Logger.getGlobal().log(Level.SEVERE, "Failed to publish ", e);
        }
    }

    public void publish(String packet, String channel) {
        try {
            Jedis jedis = null;
            try {
                jedis = jedisFactory.getPool().getResource();
                jedis.publish(channel, packet);
            } finally {
                if (jedis != null) {
                    jedis.close();
                }
            }
        } catch (Exception e) {
            Logger.getGlobal().log(Level.SEVERE, "Failed to publish ", e);
        }
    }

    public void publish(PacketImpl packet, String channel) {
        this.publish(packet.write(), channel);
    }
}
