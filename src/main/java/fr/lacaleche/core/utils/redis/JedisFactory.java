package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.redis.packet.PacketManagerImpl;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.List;

public class JedisFactory {

    private static JedisFactory instance;

    private JedisPool jedisPool;
    private PacketManager packetManager;
    

    public JedisFactory() {
        instance = this;
        Config apiConfig = CalecheCore.get().getConfig();
        JedisPoolConfig config = new JedisPoolConfig();
        config.setTestOnBorrow(true);



        this.connect(config,
                apiConfig.getString("redis.ip", "192.168.1.42"),
                apiConfig.getInt("redis.port", 6379),
                apiConfig.getInt("redis.timeout", 300),
                apiConfig.getString("redis.pass", ""));

        this.packetManager = new PacketManagerImpl(this);
        this.subscribeChannels();
    }

    public JedisPool getPool() {
        return jedisPool;
    }

    public static JedisFactory getInstance() {
        return instance;
    }

    public PacketManager getPacketManager() {
        return packetManager;
    }

    private void subscribeChannels() {
        final JedisFactory factory = this;
        final Subscriber subscriber = this.getPacketManager().getSubscriber();
        new Thread(() -> {
            try (Jedis jedis = factory.getPool().getResource()) {
                jedis.subscribe(subscriber, factory.getPacketManager().getSubscribers().toArray(new String[]{}));
            }
        }).start();
    }

    private void connect(JedisPoolConfig config, String host, int port, int timeout, String password) {
        if (password.isBlank()) {
            this.jedisPool = new JedisPool(config, host, port, timeout);
        } else {
            this.jedisPool = new JedisPool(config, host, port, timeout, password);
        }
    }
    
    public void close() {
        this.getPacketManager().getSubscriber().unsubscribe();
        this.getPool().getResource().close();
    }
}
