package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import redis.clients.jedis.Jedis;

public class Publisher {

    private JedisFactory jedisFactory;

    public Publisher(JedisFactory jedisFactory) {
        this.jedisFactory = jedisFactory;
    }

    public void publish(String packet, String channel) {
        try (Jedis jedis = jedisFactory.getPool().getResource()) {
            jedis.publish(channel, packet);
        } catch (Exception e) {
            if (Core.get().isDisabling())
                Logger.warning("Failed to publish %s to %s because the server is shutting down", packet, channel);
            else Logger.catchThrowable("Failed to publish ", e);
        }
    }

    public void publish(PacketImpl packet, String channel) {
        this.publish(packet.write(), channel);
    }

}
