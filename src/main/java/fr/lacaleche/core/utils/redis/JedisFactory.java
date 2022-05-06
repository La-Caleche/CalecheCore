package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.jyaml.Config;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.List;

public class JedisFactory {

    private static JedisFactory instance;

    private JedisPool jedisPool;
    private Publisher publisher;
    private ProtocolManager manager;
    private Subscriber subscriber;
    
    private List<String> subscribers;
    
    public JedisFactory() {
        instance = this;
        Config apiConfig = CalecheCore.get().getConfig();
        JedisPoolConfig config = new JedisPoolConfig();
        config.setTestOnBorrow(true);
        this.jedisPool = new JedisPool(config,
                apiConfig.getString("redis.ip", "192.168.1.42"),
                apiConfig.getInt("redis.port", 6379),
                apiConfig.getInt("redis.timeout", 300),
                apiConfig.getString("redis.pass", ""));
        this.publisher = new Publisher(apiConfig.getString("redis.publisher", "la-caleche"), this);
        this.subscriber = new Subscriber();
        this.subscribers = apiConfig.getStringList("redis.subscribers");
        this.manager = new ProtocolManager();
        this.subscribeChannels();
    }

    public JedisPool getPool() {
        return jedisPool;
    }

    public static JedisFactory getInstance() {
        return instance;
    }

    public Publisher getPublisher() {
        return publisher;
    }

    public List<String> getSubscribers() {
        return subscribers;
    }
    
    public Subscriber getSubscriber() {
        return subscriber;
    }
    
    public ProtocolManager getManager() {
        return manager;
    }

    private void subscribeChannels() {
        final JedisFactory factory = this;
        final Subscriber subscriber = this.getSubscriber();
        new Thread(new Runnable() {
            public void run() {
                try (Jedis jedis = factory.getPool().getResource()) {
                    jedis.subscribe(subscriber, factory.getSubscribers().toArray(new String[]{}));
                }
            }
        }).start();
    }
    
    public void close() {
        this.getSubscriber().unsubscribe();
        this.getPool().getResource().close();
    }
}
