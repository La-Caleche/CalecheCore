package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.redis.ProtocolManager;
import fr.lacaleche.core.utils.redis.Publisher;
import fr.lacaleche.core.utils.redis.Subscriber;

public class PacketManagerImpl implements PacketManager {

    private ProtocolManager manager;
    private Publisher publisher;
    private Subscriber subscriber;

    public PacketManagerImpl(JedisFactory factory) {
        Config apiConfig = Core.get().getConfig();

        this.publisher = new Publisher(factory);
        this.subscriber = new Subscriber();
        this.manager = new ProtocolManager();
    }

    @Override
    public void publish(PacketImpl packet, String channel) {
        this.publisher.publish(packet, channel);
    }

    @Override
    public void publish(String packet, String channel) {
        this.publisher.publish(packet, channel);
    }

    @Override
    public boolean registerPacket(Class<? extends PacketImpl> packet) {
        return this.getProtocolManager().registerPacket(packet);
    }

    @Override
    public Publisher getPublisher() {
        return publisher;
    }

    @Override
    public ProtocolManager getProtocolManager() {
        return this.manager;
    }

    @Override
    public Subscriber getSubscriber() {
        return subscriber;
    }
}
