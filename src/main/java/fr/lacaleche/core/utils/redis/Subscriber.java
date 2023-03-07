package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.redis.exceptions.BadPacketException;
import fr.lacaleche.core.utils.redis.packet.PacketData;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.events.PacketReadEvent;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import redis.clients.jedis.JedisPubSub;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

public class Subscriber extends JedisPubSub {

    @Override
    public void onMessage(String channel, String message) {
        List<String> subscribedChannels = CalecheCore.get().getPacketManager().getSubscribers();
        if (subscribedChannels.contains(channel)) {
            PacketData data = new PacketData(message);
            try {
                Class<? extends PacketImpl> packet = CalecheCore.get().getPacketManager().getProtocolManager().getPacketFor(data.id());
                PacketImpl p = packet.getDeclaredConstructor().newInstance();
                p.read(data);
                p.handle();
                new PacketReadEvent(p).call();
            } catch (BadPacketException exception) {
                if (CalecheCore.get().debugEnabled()) Logger.warn("Packet not registered : %s".formatted(exception.getMessage()));
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException exception) {
                SentryAPIImpl.getInstance().captureException(exception);
            }
        }
    }
}
