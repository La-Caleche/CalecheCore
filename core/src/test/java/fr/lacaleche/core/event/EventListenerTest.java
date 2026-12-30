package fr.lacaleche.core.event;

import fr.lacaleche.core.testing.CapturedLogs;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A class whose methods hear the events. */
class EventListenerTest {

    private final EventBus events = new EventBus();
    private final List<String> heard = new ArrayList<>();

    private final class PlayerListener {

        @CoreEventHandler
        void onJoin(Joined event) {
            EventListenerTest.this.heard.add("joined " + event.name());
        }

        @CoreEventHandler
        private void onLeave(Left event) {
            EventListenerTest.this.heard.add("left " + event.name());
        }

        /** Neither a handler nor a mistake. */
        void onJoin(String name) {
            EventListenerTest.this.heard.add("never " + name);
        }
    }

    @Test
    void hearsWithEachMethodThatHasTheAnnotationUntilItIsClosed() {
        Subscription listener = this.events.add(new PlayerListener());

        this.events.call(new Joined("ana"));
        this.events.call(new Left("ana"));
        assertEquals(List.of("joined ana", "left ana"), this.heard);

        listener.close();
        listener.close();
        this.events.call(new Joined("bob"));
        this.events.call(new Left("bob"));
        assertEquals(List.of("joined ana", "left ana"), this.heard);
    }

    @Test
    void isClosedWithItsOwner() {
        OwnedEvents visits = this.events.ownedBy("visits");
        visits.add(new PlayerListener());

        visits.close();
        this.events.call(new Joined("ana"));

        assertEquals(List.of(), this.heard);
    }

    private final class InOrder {

        @CoreEventHandler(priority = EventPriority.MONITOR)
        void first(Joined event) {
            EventListenerTest.this.heard.add("monitor");
        }

        @CoreEventHandler
        void second(Joined event) {
            EventListenerTest.this.heard.add("normal");
        }

        @CoreEventHandler(priority = EventPriority.LOWEST)
        void third(Joined event) {
            EventListenerTest.this.heard.add("lowest");
        }
    }

    @Test
    void runsItsMethodsByPriority() {
        this.events.on(Joined.class, EventPriority.HIGH, joined -> this.heard.add("high"));
        this.events.add(new InOrder());

        this.events.call(new Joined("ana"));

        assertEquals(List.of("lowest", "normal", "high", "monitor"), this.heard);
    }

    private static final class Broken {

        @CoreEventHandler(priority = EventPriority.LOW)
        void onJoin(Joined event) throws IOException {
            throw new IOException("the disk is full");
        }

        @CoreEventHandler(priority = EventPriority.LOW)
        void onLeave(Left event) {
            throw new NoClassDefFoundError("com/example/Library");
        }
    }

    @Test
    void namesTheMethodThatFailsWithItsOwnExceptionAndRunsTheNextOnes() {
        this.events.add(new Broken());
        this.events.add(new PlayerListener());

        try (CapturedLogs logs = new CapturedLogs()) {
            this.events.call(new Joined("ana"));
            this.events.call(new Left("ana"));

            assertEquals(1, logs.linesWith("Broken.onJoin failed on a Joined, the next ones run"));
            assertEquals(1, logs.linesWith("Broken.onLeave failed on a Left, the next ones run"));
            assertTrue(logs.text().contains("java.io.IOException: the disk is full"), logs.text());
            assertFalse(logs.text().contains("InvocationTargetException"), logs.text());
        }
        assertEquals(List.of("joined ana", "left ana"), this.heard);
    }

    private final class NeverHeard {

        @CoreEventHandler
        void onJoin(Joined event) {
            EventListenerTest.this.heard.add("joined");
        }

        @CoreEventHandler
        void onAnything(Object event) {
        }

        @CoreEventHandler
        void onCancellable(Cancellable event) {
        }

        @CoreEventHandler
        <E extends Joined> void onGeneric(E event) {
        }

        @CoreEventHandler
        void onList(List<String> event) {
        }

        @CoreEventHandler
        void onNumber(int event) {
        }

        @CoreEventHandler
        static boolean onWrongThrice(Object event) {
            return true;
        }
    }

    @Test
    void refusesTheWholeClassForMethodsThatWouldNeverRunAndTellsThemAll() {
        String refused = assertThrows(IllegalArgumentException.class, () -> this.events.add(new NeverHeard())).getMessage();

        assertTrue(refused.startsWith("NeverHeard was not added:"), refused);
        for (String method : List.of("onAnything", "onCancellable", "onGeneric", "onNumber", "onWrongThrice"))
            assertTrue(refused.contains("\n- NeverHeard." + method + ": no event is exactly a"), refused);
        assertTrue(refused.contains("\n- NeverHeard.onList: it takes a java.util.List<java.lang.String>, and an event does not keep "
                + "what is between < and >. Take an event that is not generic."), refused);
        assertFalse(refused.contains("NeverHeard.onJoin"), refused);

        this.events.call(new Joined("ana"));
        assertEquals(List.of(), this.heard);
    }

    /** Also outside a listener class: it would never run. */
    @Test
    void refusesAHandlerOfEveryObject() {
        assertThrows(IllegalArgumentException.class, () -> this.events.on(Object.class, event -> { }));
    }

    private record Joined(String name) {
    }

    private record Left(String name) {
    }
}
