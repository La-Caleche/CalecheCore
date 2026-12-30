package fr.lacaleche.core.redis;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.Subscription;
import fr.lacaleche.core.listener.ListenerClass;
import fr.lacaleche.core.listener.ListenerMethod;
import fr.lacaleche.core.redis.packet.PacketReader;
import fr.lacaleche.core.redis.packet.Received;
import fr.lacaleche.core.redis.protocol.PacketClass;
import fr.lacaleche.core.redis.protocol.PacketMethod;
import fr.lacaleche.core.redis.protocol.PacketTexts;
import fr.lacaleche.core.redis.protocol.Token;
import fr.lacaleche.core.redis.request.Answer;
import fr.lacaleche.core.redis.request.Asked;
import fr.lacaleche.core.redis.request.PendingRequests;
import fr.lacaleche.core.redis.request.Request;
import fr.lacaleche.core.redis.transport.JedisTransport;
import fr.lacaleche.core.redis.transport.Transport;
import fr.lacaleche.core.serial.SerialException;
import fr.lacaleche.core.serial.SerialObject;
import fr.lacaleche.core.serial.Serializer;
import fr.lacaleche.core.settings.RedisSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Type;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * What servers say to each other. A packet goes to a channel, and every server that listens to it receives it, this
 * one too. A server listens to a channel named after its host, and to the main one.
 *
 * <p>Handlers never run on the main thread. They run on the one that listens to Redis, which hears nothing else
 * meanwhile: what touches the game goes to the main thread, and what is long to another. An answer comes on that same
 * thread, or on any other when nobody answered in time.
 */
public final class Redis implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(Redis.class);
    private static final Duration PATIENCE = Duration.ofSeconds(10);
    private static final String PACKET_LEAVES = "{} goes to the channel {}";

    private final Serializer serializer = new Serializer();
    private final Transport transport;
    private final DebugMode debug;
    private final PacketTexts texts;
    private final PendingRequests pending;
    private final Map<Class<?>, PacketClass<?>> packetClasses = new ConcurrentHashMap<>();
    private final Map<String, List<Handler>> handlers = new ConcurrentHashMap<>();
    private final Map<String, Integer> subscribers = new HashMap<>();

    /** @param debug shows the packets that come and go */
    public Redis(Transport transport, String host, DebugMode debug) {
        this(transport, host, debug, PATIENCE);
    }

    /** @param patience how long a request waits for its answer */
    public Redis(Transport transport, String host, DebugMode debug, Duration patience) {
        this.transport = transport;
        this.debug = debug;
        this.texts = new PacketTexts(this.serializer, host, UUID::randomUUID);
        this.pending = new PendingRequests(patience);
        this.join(host);
        transport.listen(this::read);
    }

    /**
     * Listens to the channel of this host and to the main one. Redis may be out of reach: the server starts all the
     * same, and the connection comes when it can.
     */
    public static Redis connect(RedisSettings settings, String appName, String host, DebugMode debug) {
        Redis redis = new Redis(new JedisTransport(settings, appName + "-" + host + "-subscriber", debug), host, debug);
        redis.subscribe(settings.mainChannel());
        return redis;
    }

    /** @return close it to stop listening; the channel is left when the last one who listens to it does */
    public Subscription subscribe(String channel) {
        this.join(channel);
        AtomicBoolean closed = new AtomicBoolean();
        return () -> {
            if (closed.compareAndSet(false, true)) this.leave(channel);
        };
    }

    public void publish(String channel, Record packet) {
        PacketClass<?> packetClass = this.packetClassOf(packet.getClass());
        this.send(channel, this.texts.packet(packetClass, packet), PACKET_LEAVES, packetClass.name());
    }

    /** @return what never fails: a refusal and a silence are answers too */
    public <A, P extends Record & Request<A>> CompletableFuture<Answer<A>> request(String channel, P packet) {
        PacketClass<?> packetClass = this.packetClassOf(packet.getClass());
        Token token = Token.random();
        String text = this.texts.request(packetClass, packet, token);
        CompletableFuture<Answer<A>> answer = this.pending.add(token.tokenValue(), packetClass.answer(), channel);
        this.send(channel, text, PACKET_LEAVES, packetClass.name());
        return answer;
    }

    /**
     * Gives a listener the packets its {@link PacketReader} methods take.
     *
     * @return close it for the whole listener to stop hearing; what it already received can still be answered
     * @throws IllegalArgumentException when a method could not read any packet, or when there is none. The message holds
     *                                  everything that is wrong in the class, and none of its methods hears anything
     */
    public Subscription add(Object listener) {
        ListenerClass<PacketReader> read = new ListenerClass<>(listener, PacketReader.class);
        List<PacketMethod> methods = read.methods().stream()
                .map(method -> PacketMethod.of(method, this.serializer))
                .flatMap(Optional::stream)
                .toList();
        read.refuseIfWrong();

        return Subscription.all(methods.stream().map(this::hear).toList());
    }

    @SuppressWarnings({"unchecked", "rawtypes"}) // The method takes what holds this very packet: PacketMethod has seen to it.
    private Subscription hear(PacketMethod read) {
        Class packet = read.packet();
        Consumer handler = read.method();
        return read.answers() ? this.onRequest(packet, handler) : this.on(packet, handler);
    }

    /** @return close it to stop listening */
    public <P extends Record> Subscription on(Class<P> packet, Consumer<? super Received<P>> handler) {
        PacketClass<P> packetClass = this.packetClassOf(packet);
        if (packetClass.isRequest()) throw new IllegalArgumentException("%s waits for an answer: use onRequest".formatted(packet.getName()));

        return this.add(packetClass, ListenerMethod.nameOf(handler), object -> {
            Received<P> received = this.texts.received(packetClass, object);
            return () -> handler.accept(received);
        });
    }

    /** @return close it to stop listening; what the handler already received can still be answered */
    public <A, P extends Record & Request<A>> Subscription onRequest(Class<P> packet, Consumer<? super Asked<A, P>> handler) {
        PacketClass<P> packetClass = this.packetClassOf(packet);
        return this.add(packetClass, ListenerMethod.nameOf(handler), object -> {
            Received<P> received = this.texts.received(packetClass, object);
            Token token = this.texts.tokenOf(object);
            Asked<A, P> asked = new Asked<>(received, answer -> this.send(received.from(),
                    this.texts.answer(packetClass, received.packet(), token, answer), "The answer to {} goes to the channel {}", packetClass.name()));
            return () -> handler.accept(asked);
        });
    }

    @Override
    public void close() {
        this.handlers.values().stream().flatMap(List::stream).forEach(Handler::close);
        this.pending.close();
        this.transport.close();
    }

    private synchronized void join(String channel) {
        if (this.subscribers.merge(channel, 1, Integer::sum) == 1) this.transport.subscribe(channel);
    }

    private synchronized void leave(String channel) {
        Integer left = this.subscribers.computeIfPresent(channel, (name, count) -> count == 1 ? null : count - 1);
        if (left == null) this.transport.unsubscribe(channel);
    }

    /** @param reader reads the packet, then gives the call of its handler */
    private Subscription add(PacketClass<?> packetClass, String handlerName, Function<SerialObject, Runnable> reader) {
        List<Handler> sameName = this.handlers.computeIfAbsent(packetClass.name(), name -> new CopyOnWriteArrayList<>());
        Handler handler = new Handler(sameName, handlerName, reader);
        sameName.add(handler);
        return handler;
    }

    /** @param line what the logs tell of it, with the name and the channel. Never the text, which can hold what nobody should read there */
    private void send(String channel, String text, String line, String name) {
        this.show(line, name, channel);
        this.transport.publish(channel, text);
    }

    private void show(String line, Object... values) {
        LOGGER.atLevel(this.debug.detailLevel()).log(line, values);
    }

    /**
     * The logs name the packet and never show it, as when it is sent. Of a field that has not the right type, they show the
     * start of the value.
     */
    private void read(String channel, String text) {
        try {
            SerialObject object = this.serializer.read(text);
            String name = this.texts.nameOf(object);
            if (name == null) this.show("A text that names no packet comes from the channel {}: nobody reads it", channel);
            else if (this.texts.isAnswer(object)) this.endRequest(name, channel, object);
            else this.hand(name, channel, object);
        } catch (SerialException exception) {
            LOGGER.warn("Unreadable packet from the channel {}: {}", channel, exception.getMessage());
        }
    }

    private void hand(String name, String channel, SerialObject object) {
        List<Handler> readers = this.handlers.getOrDefault(name, List.of());
        this.show(readers.isEmpty() ? "{} comes from the channel {}: nobody reads it here" : "{} comes from the channel {}", name, channel);
        readers.forEach(handler -> handle(name, channel, handler, object));
    }

    private static void handle(String name, String channel, Handler handler, SerialObject object) {
        if (handler.closed) return;

        try {
            readCall(name, channel, handler, object).ifPresent(Runnable::run);
        } catch (Throwable throwable) { // The next ones have nothing to do with it.
            LOGGER.error("{} failed on a {}, the next ones run", handler.name, name, throwable);
        }
    }

    /** Apart from the call: what the handler reads itself, and cannot, is its own failure. */
    private static Optional<Runnable> readCall(String name, String channel, Handler handler, SerialObject object) {
        try {
            return Optional.of(handler.reader.apply(object));
        } catch (SerialException exception) {
            LOGGER.warn("Unreadable {} from the channel {}: {}", name, channel, exception.getMessage());
            return Optional.empty();
        }
    }

    private void endRequest(String name, String channel, SerialObject object) {
        Token token = this.texts.tokenOf(object);
        Type type = token == null ? null : this.pending.typeOf(token.tokenValue());
        if (type == null) {
            this.show("The answer to {} comes from the channel {}: nobody waits for it, or not any more", name, channel);
            return;
        }
        this.show("The answer to {} comes from the channel {}", name, channel);
        this.pending.answer(token.tokenValue(), this.readAnswer(object, type));
    }

    private Answer<?> readAnswer(SerialObject object, Type type) {
        if (!this.texts.isAccepted(object)) return Answer.rejected(object.asText("response"));

        try {
            return Answer.accepted(object.field("response", type));
        } catch (SerialException exception) {
            return Answer.missing("Unreadable answer: " + exception.getMessage());
        }
    }

    @SuppressWarnings("unchecked") // The key is the class that packetClass describes.
    private <P extends Record> PacketClass<P> packetClassOf(Class<P> packet) {
        return (PacketClass<P>) this.packetClasses.computeIfAbsent(packet, type -> PacketClass.of(packet, this.serializer));
    }

    /** What receives the packets of one name, until it is closed. */
    private static final class Handler implements Subscription {

        private final List<Handler> sameName;
        private final String name;
        private final Function<SerialObject, Runnable> reader;
        private volatile boolean closed;

        private Handler(List<Handler> sameName, String name, Function<SerialObject, Runnable> reader) {
            this.sameName = sameName;
            this.name = name;
            this.reader = reader;
        }

        @Override
        public void close() {
            this.closed = true;
            this.sameName.remove(this);
        }
    }
}
