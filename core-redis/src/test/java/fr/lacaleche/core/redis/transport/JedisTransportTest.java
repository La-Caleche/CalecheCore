package fr.lacaleche.core.redis.transport;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.redis.testing.CapturedLogs;
import fr.lacaleche.core.settings.RedisSettings;
import fr.lacaleche.core.settings.Secret;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.IOException;
import java.net.InetAddress;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Timeout(20)
class JedisTransportTest {

    private static final int TIMEOUT = 15_000;

    private final List<Transport> opened = new ArrayList<>();
    private final AtomicLong clock = new AtomicLong();
    private Set<Thread> listeningBefore;
    private FakeRedis redis;

    @BeforeEach
    void startRedis() throws IOException {
        this.listeningBefore = listeningThreads();
        this.redis = new FakeRedis();
    }

    @AfterEach
    void closeAll() throws IOException {
        this.redis.close();
        this.opened.forEach(Transport::close);
    }

    @Test
    void carriesTextsBothWays() throws Exception {
        Transport one = this.open();
        Transport two = this.open();
        BlockingQueue<String> read = listen(two, "creative-2");
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");
        two.subscribe("global");
        this.redis.awaitAnswered("SUBSCRIBE", "global");

        one.publish("creative-2", "Été");
        one.publish("elsewhere", "no");
        one.publish("global", "second");

        assertEquals("creative-2 Été", read.take());
        assertEquals("global second", read.take());

        two.unsubscribe("global");
        this.redis.awaitAnswered("UNSUBSCRIBE", "global");
        one.publish("global", "third");
        one.publish("creative-2", "fourth");
        assertEquals("creative-2 fourth", read.take());
    }

    @Test
    void givesThePasswordAndTheName() throws Exception {
        listen(this.open(), "creative-2");

        this.redis.awaitAnswered("AUTH", "invented");
        this.redis.awaitAnswered("CLIENT", "test-subscriber");
    }

    @Test
    void waitsForARedisThatIsNotThereYet() throws Exception {
        this.redis.hangUp(true);
        Transport transport = this.open();
        BlockingQueue<String> read = listen(transport, "creative-2");
        try (CapturedLogs logs = new CapturedLogs()) {
            transport.publish("creative-2", "lost");
            logs.await("A packet for creative-2 is lost");
        }

        this.redis.hangUp(false);
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");
        transport.publish("creative-2", "found");

        assertEquals("creative-2 found", read.take());
    }

    @Test
    void comesBackWhenTheConnectionIsCut() throws Exception {
        Transport transport = this.open();
        BlockingQueue<String> read = listen(transport, "creative-2");
        // The second one is for the channels that came while the first was on its way.
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");

        this.redis.hangUp(false);
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");
        transport.publish("creative-2", "again");

        assertEquals("creative-2 again", read.take());
    }

    @Test
    void goesOnTryingWithAPortThatCannotBe() throws Exception {
        this.assertGoesOnTrying(70_000, TIMEOUT);
    }

    @Test
    void goesOnTryingWithATimeoutThatCannotBe() throws Exception {
        this.assertGoesOnTrying(this.redis.port(), -1);
    }

    private void assertGoesOnTrying(int port, int timeout) throws Exception {
        try (CapturedLogs logs = new CapturedLogs()) {
            Transport transport = this.open(port, timeout);
            transport.listen((channel, text) -> { });

            logs.await("trying again every");

            assertTrue(this.listeningThread().isAlive());
            transport.publish("creative-2", "lost");
            logs.await("A packet for creative-2 is lost");
        }
    }

    @Test
    void aFailingReaderKeepsListeningAndItsTextIsNotLogged() throws Exception {
        BlockingQueue<String> read = new LinkedBlockingQueue<>();
        Transport transport = this.open();
        transport.subscribe("creative-2");
        transport.listen((channel, text) -> {
            if (text.startsWith("bad")) throw new IllegalStateException("on purpose");
            if (text.startsWith("worse")) throw new NoClassDefFoundError("com/example/Library");
            if (text.startsWith("worst")) throw new StackOverflowError();
            read.add(text);
        });
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");

        try (CapturedLogs logs = new CapturedLogs()) {
            transport.publish("creative-2", "bad hunter2");
            transport.publish("creative-2", "worse hunter2");
            transport.publish("creative-2", "worst hunter2");
            transport.publish("creative-2", "good");

            assertEquals("good", read.take());
            assertEquals(3, logs.linesWith("creative-2"), logs.text());
            assertTrue(logs.text().contains("on purpose"), logs.text());
            assertFalse(logs.text().contains("hunter2"), logs.text());
        }
    }

    @Test
    void doesNotHearAChannelLeftBeforeRedisAnswered() throws Exception {
        this.redis.hold(command -> command.equals("SUBSCRIBE"));
        Transport transport = this.open();
        transport.subscribe("left");
        BlockingQueue<String> read = listen(transport, "creative-2");
        this.redis.awaitReceived("SUBSCRIBE", "left");

        transport.unsubscribe("left");
        this.redis.release();
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");
        transport.publish("left", "no");
        transport.publish("creative-2", "yes");

        assertEquals("creative-2 yes", read.take());
    }

    @Test
    void dropsAndCountsWhatWaitedTooLongForRedis() throws Exception {
        Transport transport = this.open();
        transport.publish("proxy", "first");
        this.redis.awaitAnswered("PUBLISH", "first");
        this.redis.awaitReceived("PUBLISH", "first");
        this.redis.hold(command -> true);
        transport.publish("proxy", "hanging");
        this.redis.awaitReceived("PING", "PING");

        transport.publish("proxy", "stale");
        transport.publish("proxy", "stale");
        this.clock.addAndGet(Duration.ofMillis(5001).toNanos());
        transport.publish("proxy", "fresh");
        try (CapturedLogs logs = new CapturedLogs()) {
            this.redis.release();
            this.redis.awaitAnswered("PUBLISH", "hanging");
            this.redis.awaitAnswered("PUBLISH", "fresh");
            transport.publish("proxy", "next");
            this.redis.awaitAnswered("PUBLISH", "next");

            assertEquals(1, logs.linesWith("waited more than 5 s for Redis"), logs.text());
            assertEquals(1, logs.linesWith(this.redis.port() + "/0: 2"), logs.text());
        }
        assertFalse(this.redis.answered.stream().anyMatch(command -> command.contains("stale")));
    }

    @Test
    void countsWhatWaitedTooLongWhenNothingComesNext() throws Exception {
        Transport transport = this.open();
        this.redis.hold(command -> true);
        transport.publish("proxy", "hanging");
        this.redis.awaitReceived("AUTH", "invented");
        transport.publish("proxy", "stale");
        this.clock.addAndGet(Duration.ofMillis(5001).toNanos());

        try (CapturedLogs logs = new CapturedLogs()) {
            this.redis.release();

            logs.await("waited more than 5 s for Redis");
            logs.await(this.redis.port() + "/0: 1");
        }
    }

    @Test
    void sendsTheLastPacketBeforeItCloses() throws Exception {
        Transport transport = this.open();
        listen(transport, "creative-2");
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");

        transport.publish("proxy", "goodbye");
        transport.close();
        transport.publish("proxy", "too late");

        this.redis.awaitAnswered("PUBLISH", "goodbye");
        assertFalse(this.redis.answered.stream().anyMatch(command -> command.contains("late")));
    }

    @Test
    void stopsListeningEvenWhenRedisIsSilent() throws Exception {
        Transport transport = this.open();
        listen(transport, "creative-2");
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");
        this.redis.awaitAnswered("SUBSCRIBE", "creative-2");
        Thread listening = this.listeningThread();
        assertTrue(listening.isDaemon());
        this.redis.hold(command -> true);

        transport.close();

        assertTrue(listening.join(Duration.ofSeconds(5)), "redis-listen is still alive");
    }

    @Test
    void stopsListeningWhenRedisHasNotAnsweredYet() throws Exception {
        this.redis.hold(command -> command.equals("SUBSCRIBE"));
        Transport transport = this.open();
        listen(transport, "creative-2");
        this.redis.awaitReceived("SUBSCRIBE", "creative-2");
        Thread listening = this.listeningThread();

        transport.close();

        assertTrue(listening.join(Duration.ofSeconds(5)), "redis-listen is still alive");
    }

    /** Jedis opens a new connection when it finds its own closed there. */
    @Test
    void stopsListeningWhenItIsClosedBetweenTwoCommands() throws Exception {
        Transport transport = this.open();
        try (CapturedLogs logs = new CapturedLogs("Connected to Redis", transport::close)) {
            listen(transport, "creative-2");
            logs.await("Connected to Redis");

            for (Thread thread : this.listeningNow()) assertTrue(thread.join(Duration.ofSeconds(5)), "redis-listen is still alive");
        }
    }

    /** Closed at once, a transport may be anywhere between its first line and its first channel. */
    @Test
    void stopsListeningWhateverTheMoment() throws Exception {
        for (int time = 0; time < 200; time++) {
            Transport transport = this.open();
            listen(transport, "creative-2");
            Set<Thread> listening = this.listeningNow();

            transport.close();

            for (Thread thread : listening) assertTrue(thread.join(Duration.ofSeconds(2)), "redis-listen is still alive, time " + time);
        }
    }

    private Transport open() {
        return this.open(this.redis.port(), TIMEOUT);
    }

    private Transport open(int port, int timeout) {
        String address = InetAddress.getLoopbackAddress().getHostAddress();
        Transport transport = new JedisTransport(new RedisSettings(address, port, timeout, new Secret("invented"), 0, "nymbis"),
                "test-subscriber", new DebugMode(false), Duration.ofMillis(20), this.clock::get);
        this.opened.add(transport);
        return transport;
    }

    private Thread listeningThread() {
        Set<Thread> listening = this.listeningNow();
        assertEquals(1, listening.size());
        return listening.iterator().next();
    }

    private Set<Thread> listeningNow() {
        Set<Thread> listening = listeningThreads();
        listening.removeAll(this.listeningBefore);
        return listening;
    }

    private static Set<Thread> listeningThreads() {
        return Thread.getAllStackTraces().keySet().stream()
                .filter(thread -> thread.getName().equals("redis-listen"))
                .collect(Collectors.toSet());
    }

    private static BlockingQueue<String> listen(Transport transport, String channel) {
        BlockingQueue<String> read = new LinkedBlockingQueue<>();
        transport.subscribe(channel);
        transport.listen((from, text) -> read.add(from + " " + text));
        return read;
    }
}
