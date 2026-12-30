package fr.lacaleche.core.redis.transport;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.settings.RedisSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.Client;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.JedisPubSub;
import redis.clients.jedis.exceptions.JedisException;
import redis.clients.jedis.util.IOUtils;

import java.net.Socket;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

/**
 * Speaks to Redis on two threads of its own, one that sends and one that listens: whoever publishes never waits for it.
 * Only {@link #close()} does, a few seconds at most.
 *
 * <p>Redis may be out of reach when the server starts, or go away: the listening thread comes back to it, and what is
 * sent meanwhile is lost, with a warning.
 */
public final class JedisTransport implements Transport {

    private static final Logger LOGGER = LoggerFactory.getLogger(JedisTransport.class);
    private static final Duration RETRY = Duration.ofSeconds(5);
    private static final Duration LAST_WORDS = Duration.ofSeconds(5);
    /** Shorter than a request waits: nobody receives a question that is already given up. */
    private static final Duration STALE = Duration.ofSeconds(5);

    private final RedisSettings settings;
    private final String address;
    private final String clientName;
    private final DebugMode debug;
    private final Duration retry;
    private final LongSupplier clock;
    private final JedisPool pool;
    private final BlockingQueue<Runnable> toSend = new LinkedBlockingQueue<>();
    private final ExecutorService sender = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, this.toSend,
            Thread.ofPlatform().name("redis-send").daemon().factory());
    private final Set<String> channels = ConcurrentHashMap.newKeySet();
    private final CountDownLatch closed = new CountDownLatch(1);
    private final LiveConnection connection = new LiveConnection();

    private BiConsumer<String, String> reader = (channel, text) -> { };
    private Thread listener;
    private volatile Socket listening;
    /** Only the sending thread counts. */
    private int stale;

    /** @param clientName what Redis calls this connection in its list of clients */
    public JedisTransport(RedisSettings settings, String clientName, DebugMode debug) {
        this(settings, clientName, debug, RETRY, System::nanoTime);
    }

    JedisTransport(RedisSettings settings, String clientName, DebugMode debug, Duration retry, LongSupplier clock) {
        this.settings = settings;
        this.debug = debug;
        this.address = "%s:%d/%d".formatted(settings.ip(), settings.port(), settings.database());
        this.clientName = clientName;
        this.retry = retry;
        this.clock = clock;

        JedisPoolConfig config = new JedisPoolConfig();
        config.setTestOnBorrow(true);
        config.setMaxWaitMillis(1000);
        this.pool = new JedisPool(config, settings.ip(), settings.port(), settings.timeout(),
                settings.pass().value().isBlank() ? null : settings.pass().value(), settings.database());
    }

    /** A text whose turn comes too late, after a Redis that hung, is not sent: the others have gone on without it. */
    @Override
    public void publish(String channel, String text) {
        long givenAt = this.clock.getAsLong();
        try {
            this.sender.execute(() -> this.send(channel, text, givenAt));
        } catch (RejectedExecutionException exception) {
            LOGGER.atLevel(this.debug.detailLevel()).log("A packet for {} is not sent: this server stops", channel);
        }
    }

    @Override
    public synchronized void listen(BiConsumer<String, String> reader) {
        if (this.listener != null) throw new IllegalStateException("Already listening");

        this.reader = reader;
        this.listener = Thread.ofPlatform().name("redis-listen").daemon().start(this::stayConnected);
    }

    @Override
    public void subscribe(String channel) {
        if (this.channels.add(channel)) this.connection.tell(pubSub -> pubSub.subscribe(channel));
    }

    @Override
    public void unsubscribe(String channel) {
        if (this.channels.remove(channel)) this.connection.tell(pubSub -> pubSub.unsubscribe(channel));
    }

    /** What was given to {@link #publish} leaves first: a server says goodbye with its last packet. */
    @Override
    public void close() {
        this.sender.shutdown();
        try {
            if (!this.sender.awaitTermination(LAST_WORDS.toMillis(), TimeUnit.MILLISECONDS))
                LOGGER.warn("Redis did not take the last packets in {} s", LAST_WORDS.toSeconds());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        this.closed.countDown();
        // Redis may say nothing for ever: the end of its socket is what frees the thread that listens.
        IOUtils.closeQuietly(this.listening);
        this.pool.close();
    }

    private void send(String channel, String text, long givenAt) {
        boolean tooLate = this.clock.getAsLong() - givenAt > STALE.toNanos();
        if (tooLate) this.stale++;
        if (this.stale > 0 && (!tooLate || this.toSend.isEmpty())) {
            LOGGER.warn("Packets not sent because they waited more than {} s for Redis at {}: {}", STALE.toSeconds(), this.address, this.stale);
            this.stale = 0;
        }
        if (tooLate) return;

        try (Jedis jedis = this.pool.getResource()) {
            jedis.publish(channel, text);
        } catch (JedisException exception) {
            LOGGER.warn("A packet for {} is lost, Redis at {} does not answer: {}", channel, this.address, exception.getMessage());
        }
    }

    private void stayConnected() {
        boolean told = false;
        while (!this.isClosed()) {
            try (Jedis jedis = new ListeningJedis()) {
                if (!this.settings.pass().value().isBlank()) jedis.auth(this.settings.pass().value());
                jedis.clientSetname(this.clientName);
                LOGGER.info("Connected to Redis at {}", this.address);
                told = false;
                this.connection.listenUntilCut(jedis);
            } catch (RuntimeException exception) { // Jedis has its own, and Java others for a port that cannot be.
                if (this.isClosed()) return;
                if (!told)
                    LOGGER.warn("Redis at {} does not answer, trying again every {} s: {}", this.address, this.retry.toSeconds(), exception.getMessage());
                told = true;
            }
            if (this.waitOrClosed()) return;
        }
    }

    private void read(String channel, String text) {
        // Left before Redis answered the first time: it still sends it.
        if (!this.channels.contains(channel)) return;

        try {
            this.reader.accept(channel, text);
        } catch (Throwable throwable) { // It would end this thread, and the server would hear nothing until it restarts.
            LOGGER.error("Failed to read a packet from the channel {}", channel, throwable);
        }
    }

    private boolean isClosed() {
        return this.closed.getCount() == 0;
    }

    private boolean waitOrClosed() {
        try {
            return this.closed.await(this.retry.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return true;
        }
    }

    /**
     * Ends a connection that comes once this is closed. Jedis opens a new one by itself when it finds its own closed
     * between two commands, and would listen on it for ever.
     */
    private final class ListeningJedis extends Jedis {

        private ListeningJedis() {
            RedisSettings redis = JedisTransport.this.settings;
            this.client = new Client(redis.ip(), redis.port()) {
                @Override
                public void connect() {
                    if (this.isConnected()) return;

                    super.connect();
                    JedisTransport.this.listening = this.getSocket();
                    // Looked at after the socket is there to be found: close() ends it, or this does.
                    if (JedisTransport.this.isClosed()) IOUtils.closeQuietly(this.getSocket());
                }
            };
            this.client.setConnectionTimeout(redis.timeout());
            this.client.setSoTimeout(redis.timeout());
        }
    }

    /** The channels of the connection that listens, when there is one: Jedis takes a new channel only once Redis has answered. */
    private final class LiveConnection {

        private JedisPubSub current;

        void listenUntilCut(Jedis jedis) {
            JedisPubSub pubSub = new JedisPubSub() {
                @Override
                public void onMessage(String channel, String text) {
                    JedisTransport.this.read(channel, text);
                }

                @Override
                public void onSubscribe(String channel, int count) {
                    LiveConnection.this.ready(this);
                }
            };
            try {
                jedis.subscribe(pubSub, JedisTransport.this.channels.toArray(String[]::new));
            } finally {
                this.lost();
            }
        }

        /** Takes the channels that were asked for between the connection and its first answer. */
        private synchronized void ready(JedisPubSub pubSub) {
            if (this.current != null) return;

            this.current = pubSub;
            pubSub.subscribe(JedisTransport.this.channels.toArray(String[]::new));
        }

        private synchronized void lost() {
            this.current = null;
        }

        /** Without a connection, or with a dead one, there is nothing to do: the next one starts from all the channels. */
        synchronized void tell(Consumer<JedisPubSub> order) {
            if (this.current == null) return;

            try {
                order.accept(this.current);
            } catch (JedisException exception) {
                LOGGER.atLevel(JedisTransport.this.debug.detailLevel()).setCause(exception).log("The connection to Redis was lost");
            }
        }
    }
}
