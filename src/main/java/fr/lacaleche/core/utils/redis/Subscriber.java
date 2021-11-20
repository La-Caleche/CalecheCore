package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.redis.exceptions.BadPacketException;
import fr.lacaleche.core.utils.redis.packet.Packet;
import fr.lacaleche.core.utils.redis.packet.events.PacketReadEvent;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import redis.clients.jedis.JedisPubSub;

public class Subscriber extends JedisPubSub {

    @Override
    public void onMessage(String channel, String message) {
        if (channel.startsWith("la-caleche")) {
            String[] data = message.split("#");
            try {
                Class<? extends Packet> packet = CalecheCore.get().getJedisFactory().getManager().getPacketFor(Integer.parseInt(data[0]));
                Packet p = packet.newInstance();
                p.read(data);
                p.handle();
                new PacketReadEvent(p).call();
            } catch (BadPacketException exception) {
                if (CalecheCore.get().inDev()) Logger.warn("Packet not registered : %s".formatted(exception.getMessage()));
            } catch (InstantiationException | IllegalAccessException exception) {
                SentryAPIImpl.getInstance().captureException(exception);
            }
        }
    }
}
