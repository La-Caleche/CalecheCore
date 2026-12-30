package fr.lacaleche.core.event;

import fr.lacaleche.core.testing.CapturedLogs;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventBusTest {

    private final EventBus events = new EventBus();
    private final List<String> heard = new ArrayList<>();

    @Test
    void runsTheHandlersFromTheLowestPriorityToTheMonitor() {
        for (EventPriority priority : List.of(EventPriority.MONITOR, EventPriority.HIGHEST, EventPriority.HIGH,
                EventPriority.NORMAL, EventPriority.LOW, EventPriority.LOWEST)) {
            this.events.on(Moved.class, priority, moved -> this.heard.add(priority.name()));
        }

        this.events.call(new Moved());

        assertEquals(List.of("LOWEST", "LOW", "NORMAL", "HIGH", "HIGHEST", "MONITOR"), this.heard);
    }

    @Test
    void runsHandlersOfTheSamePriorityInTheOrderTheyWereGiven() {
        this.events.on(Moved.class, moved -> this.heard.add("first"));
        this.events.on(Moved.class, moved -> this.heard.add("second"));
        this.events.on(Moved.class, moved -> this.heard.add("third"));

        this.events.call(new Moved());

        assertEquals(List.of("first", "second", "third"), this.heard);
    }

    @Test
    void doesNotGiveAnEventToTheHandlersOfItsParent() {
        this.events.on(Moved.class, moved -> this.heard.add("moved"));
        this.events.on(Teleported.class, teleported -> this.heard.add("teleported"));

        this.events.call(new Teleported());

        assertEquals(List.of("teleported"), this.heard);
    }

    @Test
    void refusesAHandlerThatWouldNeverRun() {
        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> this.events.on(Cancellable.class, cancellable -> this.heard.add("never")));

        assertTrue(refused.getMessage().contains("Cancellable"), refused.getMessage());
    }

    @Test
    void logsAHandlerThatFailsAndRunsTheNextOnes() {
        this.events.on(Moved.class, moved -> {
            throw new IllegalStateException("broken handler");
        });
        this.events.on(Moved.class, moved -> {
            throw new NoClassDefFoundError("a/missing/Library");
        });
        this.events.on(Moved.class, moved -> {
            throw new StackOverflowError();
        });
        this.events.on(Moved.class, moved -> this.heard.add("next"));

        try (CapturedLogs logs = new CapturedLogs()) {
            this.events.call(new Moved());

            assertEquals(List.of("next"), this.heard);
            assertEquals(3, logs.linesWith("failed on a Moved, the next ones run"));
            assertEquals(3, logs.linesWith(EventBusTest.class.getName() + "$$Lambda"));
            assertTrue(logs.text().contains("broken handler"), logs.text());
        }
    }

    @Test
    void givesACancelledEventToTheNextHandlersAndBackToItsCaller() {
        this.events.on(Moved.class, EventPriority.LOW, moved -> moved.setCancelled(true));
        this.events.on(Moved.class, EventPriority.MONITOR, moved -> this.heard.add("cancelled: " + moved.isCancelled()));
        Moved moved = new Moved();

        assertSame(moved, this.events.call(moved));

        assertTrue(moved.isCancelled());
        assertEquals(List.of("cancelled: true"), this.heard);
    }

    @Test
    void letsAHandlerCloseItselfDuringACall() {
        List<Subscription> own = new ArrayList<>();
        own.add(this.events.on(Moved.class, moved -> {
            this.heard.add("once");
            own.getFirst().close();
        }));
        this.events.on(Moved.class, moved -> this.heard.add("always"));

        this.events.call(new Moved());
        this.events.call(new Moved());

        assertEquals(List.of("once", "always", "always"), this.heard);
    }

    @Test
    void doesNotRunAHandlerThatAnotherOneHasJustClosed() {
        List<Subscription> last = new ArrayList<>();
        this.events.on(Moved.class, moved -> last.getFirst().close());
        last.add(this.events.on(Moved.class, moved -> this.heard.add("closed")));

        this.events.call(new Moved());

        assertEquals(List.of(), this.heard);
    }

    @Test
    void keepsAHandlerGivenDuringACallForTheNextOne() {
        this.events.on(Moved.class, moved -> this.events.on(Moved.class, EventPriority.HIGH, next -> this.heard.add("added")));

        this.events.call(new Moved());
        assertEquals(List.of(), this.heard);

        this.events.call(new Moved());
        assertEquals(List.of("added"), this.heard);
    }

    @Test
    void closesOnlyTheHandlerThatIsClosedEvenTwice() {
        Subscription gone = this.events.on(Moved.class, moved -> this.heard.add("gone"));
        this.events.on(Moved.class, moved -> this.heard.add("stays"));

        gone.close();
        gone.close();
        this.events.call(new Moved());

        assertEquals(List.of("stays"), this.heard);
    }

    @Test
    void closesTheHandlersOfOneOwnerAndNoOther() {
        OwnedEvents warps = this.events.ownedBy("warps");
        warps.on(Moved.class, moved -> this.heard.add("warps"));
        warps.on(Teleported.class, teleported -> this.heard.add("warps"));
        this.events.ownedBy("chat").on(Moved.class, moved -> this.heard.add("chat"));
        this.events.on(Moved.class, moved -> this.heard.add("server"));

        warps.close();
        this.events.call(new Moved());
        this.events.call(new Teleported());

        assertEquals(List.of("chat", "server"), this.heard);
    }

    @Test
    void saysWhetherSomebodyHearsUntilTheLastOneLeaves() {
        OwnedEvents warps = this.events.ownedBy("warps");
        assertFalse(this.events.isHeard(Teleported.class));

        Subscription first = this.events.on(Teleported.class, teleported -> { });
        warps.on(Teleported.class, teleported -> { });
        assertTrue(this.events.isHeard(Teleported.class) && warps.isHeard(Teleported.class));
        assertFalse(this.events.isHeard(Moved.class));

        first.close();
        assertTrue(this.events.isHeard(Teleported.class));

        warps.close();
        assertFalse(this.events.isHeard(Teleported.class) || warps.isHeard(Teleported.class));
    }

    @Test
    void closesAtOnceAndTellsAHandlerGivenByAnOwnerThatIsStopped() {
        OwnedEvents warps = this.events.ownedBy("warps");
        warps.close();

        try (CapturedLogs logs = new CapturedLogs()) {
            warps.on(Moved.class, moved -> this.heard.add("late")).close();
            warps.on(Moved.class, moved -> this.heard.add("late"));
            this.events.call(new Moved());

            assertEquals(List.of(), this.heard);
            assertEquals(2, logs.linesWith("warps is stopped"));
        }
    }

    private static class Moved implements Cancellable {

        private boolean cancelled;

        @Override
        public boolean isCancelled() {
            return this.cancelled;
        }

        @Override
        public void setCancelled(boolean cancelled) {
            this.cancelled = cancelled;
        }
    }

    private static final class Teleported extends Moved {
    }
}
