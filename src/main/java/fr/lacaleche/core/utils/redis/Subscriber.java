package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.exceptions.BadPacketException;
import fr.lacaleche.core.utils.redis.packet.PacketData;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.events.PacketReadEvent;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPubSub;

import java.lang.reflect.InvocationTargetException;

public class Subscriber extends JedisPubSub {

    private Jedis jedis;

    @Override
    public void onMessage(String channel, String message) {
        if (Core.get().isDisabling()) throw new RuntimeException("Application is disabled. The subscriber should be closed.");

        Logger.customDebugWCheck("Received message on channel %s : %s", channel, message);
        PacketData data = new PacketData(message);
        try {
            Class<? extends PacketImpl> packet = Core.get().getPacketManager().getProtocolManager().getPacketFor(data.id());
            PacketImpl p = packet.getDeclaredConstructor().newInstance();
            p.read(data);
            p.handle();
            new PacketReadEvent(p, data).call();
        } catch (BadPacketException exception) {
            if (Core.get().debugEnabled()) Logger.warn("Packet not registered : %s", exception.getMessage());
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
        }
    }

    public void setJedis(Jedis jedis) {
        this.jedis = jedis;
    }

    public void close() {
        if (jedis != null) {
            jedis.close();
            this.jedis = null;
        }
    }

}
