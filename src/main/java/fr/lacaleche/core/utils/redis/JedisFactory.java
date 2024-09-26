package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.redis.packet.PacketManagerImpl;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class JedisFactory {

    private static JedisFactory instance;

    private JedisPool jedisPool;
    private PacketManager packetManager;
    private ExecutorService executorService;

    public JedisFactory() {
        instance = this;
        Config apiConfig = Core.get().conf().getConfig();
        JedisPoolConfig config = new JedisPoolConfig();
        config.setTestOnBorrow(true);
        config.setMaxWaitMillis(1000);
        config.setMaxTotal(12);

        this.connect(config,
                apiConfig.getString("redis.ip", "192.168.1.42"),
                apiConfig.getInt("redis.port", 6379),
                apiConfig.getInt("redis.timeout", 300),
                apiConfig.getString("redis.pass", ""));
        this.getPool().getResource().select(apiConfig.getInt("redis.database", 0));

        this.executorService = Executors.newFixedThreadPool(10);
        this.packetManager = new PacketManagerImpl(this);
        this.subscribe(Core.get().conf().getMainRedisChannel());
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

    public void subscribe(String channel) {
        final Subscriber subscriber = this.getPacketManager().getSubscriber();
        Future<?> future = executorService.submit(() -> {
            try (Jedis jedis = this.getPool().getResource()) {
                jedis.clientSetname(Core.get().conf().getAppName() + "-" + Core.get().conf().getHost() + "-" + channel + "-subscriber");
                subscriber.setJedis(jedis);
                jedis.subscribe(subscriber, channel);
            }
        });
        if (future.isDone()) {
            Logger.warn("-".repeat(50));
            Logger.warn("-".repeat(50));
            Logger.warn("Jedis subscribed to %s", channel);
            Logger.warn("-".repeat(50));
            Logger.warn("-".repeat(50));
        }
    }

    private void connect(JedisPoolConfig config, String host, int port, int timeout, String password) {
        if (password.isBlank()) {
            this.jedisPool = new JedisPool(config, host, port, timeout);
        } else {
            this.jedisPool = new JedisPool(config, host, port, timeout, password);
        }
    }

    public void close() {
        Subscriber subscriber = getPacketManager().getSubscriber();
        subscriber.unsubscribe();
        subscriber.close();

        getPool().close();

        executorService.shutdown();
        try {
            Logger.debug("Waiting for Redis executorService to close, 5 seconds timeout...");
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
    }
}
