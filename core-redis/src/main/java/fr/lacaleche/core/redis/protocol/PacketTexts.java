package fr.lacaleche.core.redis.protocol;

import fr.lacaleche.core.redis.packet.Received;
import fr.lacaleche.core.redis.request.Answer;
import fr.lacaleche.core.redis.request.Request;
import fr.lacaleche.core.serial.SerialObject;
import fr.lacaleche.core.serial.Serializer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Packets to the texts on Redis: the packet's own fields, then what every packet says. The names and their order are
 * those of Core 2.
 */
public final class PacketTexts {

    /** The names of what every packet or request says, besides its own fields. */
    static final Set<String> ENVELOPE = Set.of("id", "uuid", "from", "token", "packetType", "response", "result");

    private final Serializer serializer;
    private final String host;
    private final Supplier<UUID> ids;

    /** @param host this server's name, written in each packet as its sender */
    public PacketTexts(Serializer serializer, String host, Supplier<UUID> ids) {
        this.serializer = serializer;
        this.host = host;
        this.ids = ids;
    }

    public String packet(PacketClass<?> packetClass, Record packet) {
        return this.serializer.write(packet, this.sender(packetClass));
    }

    public <P extends Record & Request<?>> String request(PacketClass<?> packetClass, P packet, Token token) {
        return this.exchange(packetClass, packet, token, Exchange.REQUEST, packet.blank(), Result.PENDING);
    }

    public String answer(PacketClass<?> packetClass, Record packet, Token token, Answer<?> answer) {
        return this.exchange(packetClass, packet, token, Exchange.ANSWER,
                answer.isAccepted() ? answer.value() : answer.reason(), answer.isAccepted() ? Result.ACCEPT : Result.REJECT);
    }

    /** @return the packet's name, null when the object is not a packet */
    public String nameOf(SerialObject object) {
        return object.has("id") ? object.asText("id") : null;
    }

    public <P extends Record> Received<P> received(PacketClass<P> packetClass, SerialObject object) {
        return new Received<>(object.as(packetClass.type()), object.asText("from"), object.field("uuid", UUID.class));
    }

    public Token tokenOf(SerialObject object) {
        return object.field("token", Token.class);
    }

    public boolean isAnswer(SerialObject object) {
        return object.field("packetType", Exchange.class) == Exchange.ANSWER;
    }

    public boolean isAccepted(SerialObject object) {
        return object.field("result", Result.class) == Result.ACCEPT;
    }

    private String exchange(PacketClass<?> packetClass, Record packet, Token token, Exchange exchange, Object response, Result result) {
        Map<String, Object> more = new LinkedHashMap<>();
        more.put("token", token);
        more.put("packetType", exchange);
        more.put("response", response);
        more.put("result", result);
        more.putAll(this.sender(packetClass));
        return this.serializer.write(packet, more);
    }

    private Map<String, Object> sender(PacketClass<?> packetClass) {
        Map<String, Object> sender = new LinkedHashMap<>();
        sender.put("id", packetClass.name());
        sender.put("uuid", this.ids.get());
        sender.put("from", this.host);
        return sender;
    }

    private enum Exchange { REQUEST, ANSWER, FAILED }

    private enum Result { ACCEPT, REJECT, PENDING }
}
