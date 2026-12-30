package fr.lacaleche.core.redis.transport;

import java.util.function.BiConsumer;

/** Carries texts between servers. A running server has a {@link JedisTransport}. */
public interface Transport extends AutoCloseable {

    /** Sends a text to who listens to the channel. Returns at once; texts go in the order they were given, and none once closed. */
    void publish(String channel, String text);

    /** @param reader receives the channel and the text */
    void listen(BiConsumer<String, String> reader);

    void subscribe(String channel);

    void unsubscribe(String channel);

    @Override
    void close();
}
