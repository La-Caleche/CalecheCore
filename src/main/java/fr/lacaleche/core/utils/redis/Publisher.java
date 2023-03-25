package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.events.PacketWriteEvent;
import redis.clients.jedis.Jedis;

import java.util.logging.Level;

public class Publisher {

    private JedisFactory jedisFactory;

    public Publisher(JedisFactory jedisFactory) {
        this.jedisFactory = jedisFactory;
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
            Logger.catchThrowable("Failed to publish ", e);
        }
    }

    public void publish(PacketImpl packet, String channel) {
        this.publish(packet.write(), channel);
    }

}
