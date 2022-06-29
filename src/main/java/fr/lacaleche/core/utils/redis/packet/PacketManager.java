package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.utils.redis.ProtocolManager;
import fr.lacaleche.core.utils.redis.Publisher;
import fr.lacaleche.core.utils.redis.Subscriber;

import java.util.List;

public interface PacketManager {

    Publisher getPublisher();

    Subscriber getSubscriber();

    ProtocolManager getProtocolManager();

    List<String> getSubscribers();

    boolean registerPacket(Class<? extends PacketImpl> packet);

    void publish(PacketImpl packet);

    void publish(String packet, String channel);

}
