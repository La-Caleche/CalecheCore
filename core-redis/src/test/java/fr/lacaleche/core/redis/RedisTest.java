package fr.lacaleche.core.redis;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.Subscription;
import fr.lacaleche.core.redis.packet.Packet;
import fr.lacaleche.core.redis.packet.Received;
import fr.lacaleche.core.redis.request.Answer;
import fr.lacaleche.core.redis.request.Asked;
import fr.lacaleche.core.redis.request.Request;
import fr.lacaleche.core.redis.testing.CapturedLogs;
import fr.lacaleche.core.redis.transport.MemoryNetwork;
import fr.lacaleche.core.serial.SerialException;
import fr.lacaleche.core.serial.type.SerialName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RedisTest {

    private static final UUID PLAYER = UUID.fromString("99999999-8888-7777-6666-555555555555");
    private static final Connect CONNECT = new Connect(PLAYER, "creative-2");

    private final MemoryNetwork network = new MemoryNetwork();
    private final Redis creative = new Redis(this.network.join(), "creative-1", new DebugMode(false));
    private final Redis proxy = new Redis(this.network.join(), "proxy-1", new DebugMode(false));

    @Test
    void aPacketReachesWhoListensToItsChannel() {
        List<Received<Move>> atProxy = new ArrayList<>();
        List<Received<Move>> atCreative = new ArrayList<>();
        this.proxy.on(Move.class, atProxy::add);
        this.creative.on(Move.class, atCreative::add);
        Subscription main = this.proxy.subscribe("nymbis");
        this.creative.subscribe("nymbis");

        this.creative.publish("nymbis", new Move(PLAYER, "creative-2"));
        this.creative.publish("proxy-1", new Move(PLAYER, "creative-3"));
        main.close();
        this.creative.publish("nymbis", new Move(PLAYER, "creative-4"));

        assertEquals(List.of("creative-2", "creative-3"), atProxy.stream().map(received -> received.packet().server()).toList());
        assertEquals(List.of("creative-2", "creative-4"), atCreative.stream().map(received -> received.packet().server()).toList());
        assertEquals("creative-1", atProxy.getFirst().from());
    }

    @Test
    void aChannelIsLeftWithItsLastListener() {
        List<String> servers = new ArrayList<>();
        this.proxy.on(Move.class, received -> servers.add(received.packet().server()));
        Subscription first = this.proxy.subscribe("global");
        Subscription second = this.proxy.subscribe("global");

        first.close();
        first.close();
        this.creative.publish("global", new Move(PLAYER, "one is left"));
        second.close();
        this.creative.publish("global", new Move(PLAYER, "nobody is left"));

        assertEquals(List.of("one is left"), servers);
    }

    @Test
    void theChannelOfTheHostIsNeverLeft() {
        List<String> servers = new ArrayList<>();
        this.proxy.on(Move.class, received -> servers.add(received.packet().server()));

        this.proxy.subscribe("proxy-1").close();
        this.creative.publish("proxy-1", new Move(PLAYER, "a"));

        assertEquals(List.of("a"), servers);
    }

    @Test
    void aHandlerClosedByTheOneBeforeDoesNotReceiveThePacket() {
        List<Move> moves = new ArrayList<>();
        List<Subscription> next = new ArrayList<>();
        this.proxy.on(Move.class, received -> next.getFirst().close());
        next.add(this.proxy.on(Move.class, received -> moves.add(received.packet())));

        this.creative.publish("proxy-1", new Move(PLAYER, "a"));

        assertEquals(List.of(), moves);
    }

    @Test
    void nothingIsReceivedOnceAHandlerClosedRedis() {
        List<Move> moves = new ArrayList<>();
        this.proxy.on(Move.class, received -> this.proxy.close());
        this.proxy.on(Move.class, received -> moves.add(received.packet()));

        this.creative.publish("proxy-1", new Move(PLAYER, "a"));

        assertEquals(List.of(), moves);
    }

    @Test
    void aClosedHandlerReceivesNothingMore() {
        List<Move> moves = new ArrayList<>();
        Subscription handler = this.proxy.on(Move.class, received -> moves.add(received.packet()));

        this.creative.publish("proxy-1", new Move(PLAYER, "a"));
        handler.close();
        this.creative.publish("proxy-1", new Move(PLAYER, "b"));

        assertEquals(List.of(new Move(PLAYER, "a")), moves);
    }

    @Test
    void aFailingHandlerDoesNotStopTheOthers() {
        List<Move> moves = new ArrayList<>();
        this.proxy.on(Move.class, received -> {
            throw new IllegalStateException("on purpose");
        });
        this.proxy.on(Move.class, received -> {
            throw new NoClassDefFoundError("com/example/Library");
        });
        this.proxy.on(Move.class, received -> {
            throw new StackOverflowError();
        });
        this.proxy.on(Move.class, received -> moves.add(received.packet()));

        this.creative.publish("proxy-1", new Move(PLAYER, "a"));

        assertEquals(1, moves.size());
    }

    @Test
    void aRequestIsAcceptedOrRejected() {
        this.proxy.onRequest(Connect.class, asked -> {
            if (asked.packet().server().equals("creative-2")) asked.accept("Connecting to creative-2");
            else asked.reject("Server not found");
        });

        assertEquals(Answer.accepted("Connecting to creative-2"), this.creative.request("proxy-1", CONNECT).join());
        assertEquals(Answer.rejected("Server not found"), this.creative.request("proxy-1", new Connect(PLAYER, "moon")).join());
    }

    @Test
    void anAnswerMayHoldRecords() {
        List<Server> servers = List.of(new Server("paper", "creative-1", "GRASS_BLOCK", 100, 12, true, false));
        this.proxy.onRequest(ServerList.class, asked -> asked.accept(servers));

        assertEquals(servers, this.creative.request("proxy-1", new ServerList(PLAYER)).join().value());
    }

    @Test
    void anAnswerMayComeLater() {
        List<Asked<String, Connect>> asked = new ArrayList<>();
        Subscription handler = this.proxy.onRequest(Connect.class, asked::add);
        CompletableFuture<Answer<String>> answer = this.creative.request("proxy-1", CONNECT);
        handler.close();
        assertFalse(answer.isDone());

        asked.getFirst().accept("late");

        assertEquals("late", answer.join().value());
    }

    @Test
    void silenceIsAnAnswer() {
        List<Asked<String, Connect>> asked = new ArrayList<>();
        this.proxy.onRequest(Connect.class, asked::add);
        Redis hurried = new Redis(this.network.join(), "creative-3", new DebugMode(false), Duration.ofMillis(20));

        Answer<String> answer = hurried.request("proxy-1", CONNECT).join();
        asked.getFirst().accept("too late");

        assertEquals(Answer.Outcome.MISSING, answer.outcome());
        assertTrue(answer.reason().contains("proxy-1"), answer.reason());
    }

    @Test
    void aServerThatStopsAnswersItself() {
        CompletableFuture<Answer<String>> answer = this.creative.request("nobody", CONNECT);

        this.creative.close();

        assertTrue(answer.isDone());
        assertEquals(Answer.missing("This server stops"), answer.join());
    }

    /** The consoles show INFO, and leave DEBUG out. */
    @Test
    void theConsoleTellsWhatComesAndGoesInDebugModeOnly() {
        DebugMode debug = new DebugMode(true);
        Redis told = new Redis(this.network.join(), "creative-4", debug);
        told.onRequest(Connect.class, asked -> asked.accept("welcome"));
        try (CapturedLogs logs = new CapturedLogs()) {
            told.request("creative-4", CONNECT).join();
            assertEquals(0, logs.linesWith("INFO"), logs.text());

            debug.set(true);
            told.request("creative-4", CONNECT).join();
            told.publish("creative-4", new Move(PLAYER, "creative-2"));

            assertEquals(List.of(
                    "ConnectPacket goes to the channel creative-4",
                    "ConnectPacket comes from the channel creative-4",
                    "The answer to ConnectPacket goes to the channel creative-4",
                    "The answer to ConnectPacket comes from the channel creative-4",
                    "PlayerMovePacket goes to the channel creative-4",
                    "PlayerMovePacket comes from the channel creative-4: nobody reads it here"), RedisTest.console(logs));
        }
    }

    @Test
    void aProductionServerTellsNoPacketInItsConsole() {
        DebugMode production = new DebugMode(false);
        production.set(true);
        Redis server = new Redis(this.network.join(), "creative-4", production);
        try (CapturedLogs logs = new CapturedLogs()) {
            server.publish("creative-4", new Move(PLAYER, "creative-2"));

            assertEquals(List.of(), RedisTest.console(logs));
        }
    }

    private static List<String> console(CapturedLogs logs) {
        return logs.text().lines().filter(line -> line.contains(" INFO ")).map(line -> line.substring(line.indexOf(" - ") + 3)).toList();
    }

    @Test
    void aRequestToAServerThatStopsEndsAtOnce() {
        this.creative.close();

        CompletableFuture<Answer<String>> answer = this.creative.request("proxy-1", CONNECT);

        assertTrue(answer.isDone());
        assertEquals(Answer.missing("This server stops"), answer.join());
    }

    @Test
    void whatIsNotAPacketIsLeft() {
        List<Move> moves = new ArrayList<>();
        this.proxy.on(Move.class, received -> moves.add(received.packet()));

        this.network.send("proxy-1", "test");
        this.network.send("proxy-1", "{}");
        this.network.send("proxy-1", "{\"id\":\"PacketOfLater\"}");
        this.network.send("proxy-1", "{\"id\":\"PlayerMovePacket\",\"player\":3}");
        this.network.send("proxy-1", "{\"id\":\"ConnectPacket\",\"packetType\":\"ANSWER\",\"token\":null}");
        this.creative.publish("proxy-1", new Move(PLAYER, "a"));

        assertEquals(1, moves.size());
    }

    @Test
    void aWrongPacketIsToldAtOnce() {
        assertThrows(SerialException.class, () -> this.creative.publish("nymbis", new Nameless("a")));
        assertThrows(IllegalArgumentException.class, () -> this.creative.on(Connect.class, received -> { }));
    }

    @Test
    void aPacketThatHoldsAWrongRecordIsToldWhenItIsAdded() {
        SerialException refused = assertThrows(SerialException.class, () -> this.creative.on(Travel.class, received -> { }));

        assertTrue(refused.getMessage().contains("Place cannot be written: height is a float"), refused.getMessage());
    }

    @Test
    void aPacketThatHoldsANameOfTheEnvelopeIsToldWhenItIsAdded() {
        SerialException refused = assertThrows(SerialException.class, () -> this.creative.on(Named.class, received -> { }));

        assertTrue(refused.getMessage().endsWith("Named.uuid would be lost: every packet already says its own uuid. Rename it, as in playerUuid"),
                refused.getMessage());
    }

    @Test
    void anAnswerThatCannotBeWrittenIsToldWhenItIsAdded() {
        assertTellsTheAnswer("java.lang.Float", () -> this.creative.onRequest(Height.class, asked -> { }));
        assertTellsTheAnswer("java.lang.Float", () -> this.creative.request("proxy-1", new Height(PLAYER)));
        assertTellsTheAnswer("? extends", () -> this.creative.onRequest(Moves.class, asked -> { }));
        assertTellsTheAnswer("Place cannot be written: height is a float", () -> this.creative.onRequest(Places.class, asked -> { }));
    }

    @Test
    void noPacketIsWrittenInTheLogs() {
        this.proxy.on(Move.class, received -> { });
        this.proxy.onRequest(Connect.class, asked -> { });
        try (CapturedLogs logs = new CapturedLogs()) {
            this.network.send("proxy-1", "hunter2");
            this.network.send("proxy-1", "[\"hunter2\"]");
            this.network.send("proxy-1", "\"hunter2\"");
            this.network.send("proxy-1", "{\"player\":\"hunter2\",");
            this.network.send("proxy-1", "{\"id\":\"PlayerMovePacket\",\"server\":{\"password\":\"hunter2\"}}");
            this.network.send("proxy-1", "{\"id\":\"PlayerMovePacket\",\"server\":[\"hunter2\"]}");
            this.network.send("proxy-1", "{\"id\":\"PlayerMovePacket\",\"player\":\"" + "x".repeat(200) + "hunter2\"}");
            this.network.send("proxy-1", "{\"id\":\"ConnectPacket\",\"packetType\":\"ANSWER\",\"token\":[\"hunter2\"]}");
            this.creative.publish("proxy-1", new Move(PLAYER, "hunter2"));

            assertFalse(logs.text().contains("hunter2"), logs.text());
            assertEquals(3, logs.linesWith("Unreadable PlayerMovePacket"), logs.text());
            assertEquals(5, logs.linesWith("Unreadable packet from the channel proxy-1"), logs.text());
        }
    }

    @Test
    void writesWhatCoreTwoWrites() throws IOException {
        this.creative.publish("nowhere", new Move(PLAYER, "creative-2"));
        this.creative.request("nowhere", CONNECT);
        assertEquals(text("player-move"), withoutChance(this.network.texts().get(0)));
        assertEquals(text("connect-request"), withoutChance(this.network.texts().get(1)));

        this.creative.onRequest(Connect.class, asked -> {
            asked.accept("Connecting to creative-2");
            asked.reject("Server not found, Client not found");
        });
        this.network.send("creative-1", text("connect-request"));
        assertEquals(text("connect-accepted"), withoutChance(this.network.texts().get(3)));
        assertEquals(text("connect-rejected"), withoutChance(this.network.texts().get(4)));
    }

    @Test
    void understandsAnAnswerOfCoreTwo() throws IOException {
        CompletableFuture<Answer<List<Server>>> list = this.creative.request("proxy", new ServerList(PLAYER));
        String token = this.network.texts().getLast().replaceAll(".*\"tokenValue\":\"([^\"]+)\".*", "$1");

        this.network.send("creative-1", text("server-list-answer").replace("k7(Zq/>Ω&é]}abcd", token));

        assertEquals(List.of("creative-1", "dev-é"), list.join().value().stream().map(Server::host).toList());
    }

    private static void assertTellsTheAnswer(String part, Executable adding) {
        SerialException refused = assertThrows(SerialException.class, adding);

        assertTrue(refused.getMessage().contains("answer") && refused.getMessage().contains(part), refused.getMessage());
    }

    /** The witnesses were written with one id and one token. */
    private static String withoutChance(String text) {
        return text.replaceAll("\"uuid\":\"[^\"]+\"", "\"uuid\":\"11111111-2222-3333-4444-555555555555\"")
                .replaceAll("\"size\":\\d+,\"tokenValue\":\"[^\"]+\"", "\"size\":16,\"tokenValue\":\"k7(Zq/>Ω&é]}abcd\"");
    }

    private static String text(String name) throws IOException {
        try (InputStream stream = RedisTest.class.getResourceAsStream("/core-2.0.9/" + name + ".json")) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    @Packet("PlayerMovePacket")
    @SerialName("fr.lacaleche.pipe.common.packets.PlayerMovePacket")
    record Move(UUID player, String server) {
    }

    @Packet("ConnectPacket")
    @SerialName("fr.lacaleche.pipe.common.packets.ConnectPacket")
    record Connect(UUID player, String server) implements Request<String> {

        @Override
        public Object blank() {
            return "none";
        }
    }

    @Packet("ServerListPacket")
    @SerialName("fr.lacaleche.pipe.common.packets.ServerListPacket")
    record ServerList(UUID player) implements Request<List<Server>> {
    }

    @SerialName(value = "fr.lacaleche.pipe.common.utils.server.PipeServerImpl", first = true)
    record Server(String app, String host, String serverIcon, int maxPlayers, int onlinePlayers, boolean online, boolean devServer) {
    }

    @Packet("TravelPacket")
    @SerialName("test.Travel")
    record Travel(UUID player, List<Place> places) {
    }

    @SerialName("test.Place")
    record Place(String world, float height) {
    }

    @Packet("HeightPacket")
    @SerialName("test.Height")
    record Height(UUID player) implements Request<Float> {
    }

    @Packet("MovesPacket")
    @SerialName("test.Moves")
    record Moves(UUID player) implements Request<List<? extends Move>> {
    }

    @Packet("PlacesPacket")
    @SerialName("test.Places")
    record Places(UUID player) implements Request<List<Place>> {
    }

    @Packet("NamedPacket")
    @SerialName("test.Named")
    record Named(UUID uuid, String name) {
    }

    @SerialName("test.Nameless")
    record Nameless(String text) {
    }
}
