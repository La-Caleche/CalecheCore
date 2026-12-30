package fr.lacaleche.core.redis;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.CoreEventHandler;
import fr.lacaleche.core.event.Subscription;
import fr.lacaleche.core.redis.packet.Packet;
import fr.lacaleche.core.redis.packet.PacketReader;
import fr.lacaleche.core.redis.packet.Received;
import fr.lacaleche.core.redis.request.Answer;
import fr.lacaleche.core.redis.request.Asked;
import fr.lacaleche.core.redis.request.Request;
import fr.lacaleche.core.redis.testing.CapturedLogs;
import fr.lacaleche.core.redis.transport.MemoryNetwork;
import fr.lacaleche.core.serial.SerialException;
import fr.lacaleche.core.serial.type.SerialName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A class whose methods read the packets. */
class PacketListenerTest {

    private final MemoryNetwork network = new MemoryNetwork();
    private final Redis creative = new Redis(this.network.join(), "creative-1", new DebugMode(false));
    private final Redis proxy = new Redis(this.network.join(), "proxy-1", new DebugMode(false));
    private final List<String> heard = new ArrayList<>();

    private final class WarpListener {

        @PacketReader
        void onMove(Received<Moved> received) {
            PacketListenerTest.this.heard.add(received.packet().warp() + " from " + received.from());
        }

        @PacketReader
        private void onQuestion(Asked<String, WhereIs> asked) {
            if (asked.packet().warp().equals("spawn")) asked.accept("nymbis");
            else asked.reject("No warp is named " + asked.packet().warp());
        }
    }

    @Test
    void readsPacketsAndAnswersRequestsUntilItIsClosed() {
        Subscription listener = this.proxy.add(new WarpListener());

        this.creative.publish("proxy-1", new Moved("spawn"));
        assertEquals(List.of("spawn from creative-1"), this.heard);
        assertEquals(Answer.accepted("nymbis"), this.creative.request("proxy-1", new WhereIs("spawn")).join());
        assertEquals(Answer.rejected("No warp is named shop"), this.creative.request("proxy-1", new WhereIs("shop")).join());

        listener.close();
        this.creative.publish("proxy-1", new Moved("shop"));
        CompletableFuture<Answer<String>> answer = this.creative.request("proxy-1", new WhereIs("spawn"));
        assertEquals(List.of("spawn from creative-1"), this.heard);
        assertFalse(answer.isDone());
    }

    private static final class Broken {

        @PacketReader
        void onMove(Received<Moved> received) throws IOException {
            throw new IOException("the disk is full");
        }
    }

    /** Its exception is its own: the packet was read. */
    private static final class ReadsBadly {

        @PacketReader
        void onMove(Received<Moved> received) {
            throw new SerialException("the file of the warps is wrong");
        }
    }

    @Test
    void namesTheMethodThatFailsWithItsOwnExceptionAndRunsTheNextOnes() {
        this.proxy.add(new Broken());
        this.proxy.add(new ReadsBadly());
        this.proxy.add(new WarpListener());

        try (CapturedLogs logs = new CapturedLogs()) {
            this.creative.publish("proxy-1", new Moved("spawn"));

            assertEquals(1, logs.linesWith("Broken.onMove failed on a WarpMovedPacket, the next ones run"), logs.text());
            assertEquals(1, logs.linesWith("ReadsBadly.onMove failed on a WarpMovedPacket, the next ones run"), logs.text());
            assertTrue(logs.text().contains("java.io.IOException: the disk is full"), logs.text());
            assertFalse(logs.text().contains("InvocationTargetException"), logs.text());
            assertEquals(0, logs.linesWith("Unreadable"), logs.text());
        }
        assertEquals(List.of("spawn from creative-1"), this.heard);
    }

    private final class Wrong {

        @PacketReader
        void right(Received<Moved> received) {
            PacketListenerTest.this.heard.add("right");
        }

        @PacketReader
        void takesThePacketItself(Moved packet) {
        }

        @PacketReader
        void takesAnyPacket(Received<?> received) {
        }

        @PacketReader
        <P extends Record> void takesAGenericPacket(Received<P> received) {
        }

        @PacketReader
        void takesWhatIsNoPacket(Received<Nameless> received) {
        }

        @PacketReader
        void doesNotAnswer(Received<WhereIs> received) {
        }

        @PacketReader
        boolean answersItself(WhereIs question) {
            return true;
        }

        @PacketReader
        @CoreEventHandler
        void hearsBoth(Received<Moved> received) {
        }
    }

    @Test
    void refusesTheWholeClassAndTellsEveryMistake() {
        String refused = assertThrows(IllegalArgumentException.class, () -> this.proxy.add(new Wrong())).getMessage();

        String packet = PacketListenerTest.class.getName();
        String received = Received.class.getName();
        String remedy = ", which names no packet. Take a Received<ThePacket>, or an Asked<TheAnswer, ThePacket> when the packet waits for an answer.";
        assertEquals(String.join("\n",
                "Wrong was not added:",
                "- Wrong.answersItself: it returns boolean, which nobody reads. Make it void.",
                "- Wrong.hearsBoth: it has @CoreEventHandler, and only @PacketReader is read here. Make one class for each.",
                "- Wrong.answersItself: it takes a " + packet + "$WhereIs" + remedy,
                "- Wrong.doesNotAnswer: WhereIs waits for an answer. Take an Asked<TheAnswer, WhereIs>.",
                "- Wrong.takesAGenericPacket: it takes a " + received + "<P>" + remedy,
                "- Wrong.takesAnyPacket: it takes a " + received + "<?>" + remedy,
                "- Wrong.takesThePacketItself: it takes a " + packet + "$Moved" + remedy,
                "- Wrong.takesWhatIsNoPacket: its packet cannot be read. " + packet + "$Nameless is not a packet: give it @Packet(\"its name\")."),
                refused);

        this.creative.publish("proxy-1", new Moved("spawn"));
        assertEquals(List.of(), this.heard);
    }

    @Test
    void refusesAClassThatReadsNoPacket() {
        assertThrows(IllegalArgumentException.class, () -> this.proxy.add(new Object()));
    }

    @Packet("WarpMovedPacket")
    @SerialName("test.WarpMoved")
    record Moved(String warp) {
    }

    @Packet("WhereIsPacket")
    @SerialName("test.WhereIs")
    record WhereIs(String warp) implements Request<String> {
    }

    @SerialName("test.Nameless")
    record Nameless(String text) {
    }
}
