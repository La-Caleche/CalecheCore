package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.redis.ProtocolManager;
import fr.lacaleche.core.utils.redis.Publisher;
import fr.lacaleche.core.utils.redis.Subscriber;

import java.util.List;

public class PacketManagerImpl implements PacketManager {

    private Publisher publisher;
    private ProtocolManager manager;
    private Subscriber subscriber;
    private List<String> subscribers;

    public PacketManagerImpl(JedisFactory factory) {
        Config apiConfig = CalecheCore.get().getConfig();

        this.publisher = new Publisher(apiConfig.getString("redis.publisher", "la-caleche"), factory);
        this.subscriber = new Subscriber();
        this.manager = new ProtocolManager();
        this.subscribers = apiConfig.getStringList("redis.subscribers");
    }

    @Override
    public void publish(PacketImpl packet) {
        this.publisher.publish(packet);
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
    public List<String> getSubscribers() {
        return subscribers;
    }

    @Override
    public Subscriber getSubscriber() {
        return subscriber;
    }
}
