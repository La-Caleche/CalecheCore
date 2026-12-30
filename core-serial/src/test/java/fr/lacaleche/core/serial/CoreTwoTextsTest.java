package fr.lacaleche.core.serial;

import fr.lacaleche.core.serial.type.SerialName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** The texts of {@code core-2.0.9/} were written by the published Core 2.0.9 and Pipe 1.0.3, from the same values. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CoreTwoTextsTest {

    private static final UUID PLAYER = UUID.fromString("99999999-8888-7777-6666-555555555555");
    private static final Token TOKEN = new Token(16, "k7(Zq/>Ω&é]}abcd");

    private final Serializer serializer = new Serializer();

    Stream<Arguments> objects() {
        Everything everything = new Everything("Été \"quoted\" \\ / <b> \n\t\u2028 \uD83D\uDE00", -7, 9007199254740993L, 0.1, 2, true,
                PLAYER, Result.PENDING, null, new ArrayList<>(List.of(3, 1, 2)), new ArrayList<>(List.of("a", "b")),
                new LinkedHashMap<>(Map.of("i", 42)), TOKEN);
        Connect connect = new Connect(PLAYER, "creative-2");
        List<Server> servers = List.of(new Server("paper", "creative-1", "GRASS_BLOCK", 100, 12, true, false),
                new Server("paper", "dev-é", "STONE", 20, 0, false, true)).stream().toList();

        return Stream.of(
                Arguments.of("every-kind", everything, Map.of()),
                Arguments.of("connect-request", connect, CoreTwoTextsTest.request("ConnectPacket", "none")),
                Arguments.of("connect-accepted", connect, CoreTwoTextsTest.answer("ConnectPacket", "Connecting to creative-2")),
                Arguments.of("server-list-answer", new ServerList(PLAYER), CoreTwoTextsTest.answer("ServerListPacket", servers)),
                Arguments.of("server-list-answer-empty", new ServerList(null), CoreTwoTextsTest.answer("ServerListPacket", List.of())),
                Arguments.of("check-permissions-request", new CheckPermissions(List.of("ban", "kick <player>"), PLAYER),
                        CoreTwoTextsTest.request("CheckPermissionsPacket",
                                Stream.of("ban", "kick <player>").map(command -> new AllowedCommand(command, false)).toList())),
                Arguments.of("proxy-up", new ProxyUp("proxy-1", new ArrayList<>(List.of("creative-1", "creative-2"))),
                        CoreTwoTextsTest.sent("ProxyUpPacket")),
                Arguments.of("proxy-up-empty", new ProxyUp("proxy-1", new ArrayList<>()), CoreTwoTextsTest.sent("ProxyUpPacket")),
                Arguments.of("register-resource-packs", new ResourcePacks(new LinkedHashMap<>()), CoreTwoTextsTest.sent("RegisterResourcePacksPacket")));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("objects")
    void writesTheSameBytes(String name, Record object, Map<String, ?> more) throws IOException {
        assertEquals(CoreTwoTextsTest.text(name), this.serializer.write(object, more));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("objects")
    void readsThemBack(String name, Record object, Map<String, ?> more) throws IOException {
        SerialObject read = this.serializer.read(CoreTwoTextsTest.text(name));

        assertEquals(object, read.as(object.getClass()));
        if (more.containsKey("token")) assertEquals(TOKEN, read.field("token", Token.class));
        if (!more.isEmpty()) assertEquals("creative-1", read.field("from", String.class));
    }

    @Test
    void readsTheTextOfAnAnswer() throws IOException {
        SerialObject read = this.serializer.read(CoreTwoTextsTest.text("connect-accepted"));

        assertEquals("Connecting to creative-2", read.field("response", String.class));
        assertEquals(Result.ACCEPT, read.field("result", Result.class));
        assertNull(read.field("no such field", String.class));
    }

    private static Map<String, Object> request(String id, Object response) {
        return CoreTwoTextsTest.exchanged(id, "REQUEST", response, Result.PENDING);
    }

    private static Map<String, Object> answer(String id, Object response) {
        return CoreTwoTextsTest.exchanged(id, "ANSWER", response, Result.ACCEPT);
    }

    private static Map<String, Object> exchanged(String id, String packetType, Object response, Result result) {
        Map<String, Object> more = new LinkedHashMap<>();
        more.put("token", TOKEN);
        more.put("packetType", packetType);
        more.put("response", response);
        more.put("result", result);
        more.putAll(CoreTwoTextsTest.sent(id));
        return more;
    }

    private static Map<String, Object> sent(String id) {
        Map<String, Object> more = new LinkedHashMap<>();
        more.put("id", id);
        more.put("uuid", UUID.fromString("11111111-2222-3333-4444-555555555555"));
        more.put("from", "creative-1");
        return more;
    }

    private static String text(String name) throws IOException {
        try (InputStream stream = CoreTwoTextsTest.class.getResourceAsStream("/core-2.0.9/" + name + ".json")) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    enum Result { ACCEPT, REJECT, PENDING }

    @SerialName("Witness$Everything")
    record Everything(String text, int whole, long big, double real, double round, boolean flag, UUID id, Result result, String nothing,
                      List<Integer> numbers, List<String> texts, Map<String, Integer> counts, Token token) {
    }

    @SerialName("fr.lacaleche.core.utils.Token")
    record Token(int size, String tokenValue) {
    }

    @SerialName("fr.lacaleche.pipe.common.packets.ConnectPacket")
    record Connect(UUID player, String server) {
    }

    @SerialName("fr.lacaleche.pipe.common.packets.ServerListPacket")
    record ServerList(UUID player) {
    }

    @SerialName(value = "fr.lacaleche.pipe.common.utils.server.PipeServerImpl", first = true)
    record Server(String app, String host, String serverIcon, int maxPlayers, int onlinePlayers, boolean online, boolean devServer) {
    }

    @SerialName("fr.lacaleche.pipe.common.packets.CheckPermissionsPacket")
    record CheckPermissions(List<String> commands, UUID player) {
    }

    @SerialName("fr.lacaleche.pipe.common.packets.CheckPermissionsPacket$AllowedCommand")
    record AllowedCommand(String command, boolean allowed) {
    }

    @SerialName("fr.lacaleche.pipe.common.packets.ProxyUpPacket")
    record ProxyUp(String proxyHost, List<String> servers) {
    }

    @SerialName("fr.lacaleche.pipe.common.packets.RegisterResourcePacksPacket")
    record ResourcePacks(Map<String, String> resourcePacks) {
    }
}
