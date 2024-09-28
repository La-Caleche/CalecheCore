package fr.lacaleche.core.utils.redis;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.CoreConfig;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.packet.PacketManager;
import fr.lacaleche.core.utils.redis.packet.PacketManagerImpl;
import org.spongepowered.configurate.ConfigurationNode;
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
        final CoreConfig apiConfig = Core.get().conf().getConfig();

        JedisPoolConfig config = new JedisPoolConfig();
        config.setTestOnBorrow(true);
        config.setMaxWaitMillis(1000);
        config.setMaxTotal(12);

        ConfigurationNode redisNode = apiConfig.root().node("redis");
        this.connect(config,
                redisNode.node("ip").getString("localhost"),
                redisNode.node("port").getInt(6379),
                redisNode.node("timeout").getInt(300),
                redisNode.node("pass").getString(""));
        this.getPool().getResource().select(redisNode.node("database").getInt(0));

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
            Logger.warning("-".repeat(50));
            Logger.warning("-".repeat(50));
            Logger.warning("Jedis subscribed to %s", channel);
            Logger.warning("-".repeat(50));
            Logger.warning("-".repeat(50));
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
