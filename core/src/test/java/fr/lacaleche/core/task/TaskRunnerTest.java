package fr.lacaleche.core.task;

import fr.lacaleche.core.testing.CapturedLogs;
import fr.lacaleche.core.testing.FakeMainThread;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskRunnerTest {

    private static final int LONG_ENOUGH = 10;

    private final FakeMainThread mainThread = new FakeMainThread();
    private final TaskRunner tasks = TaskRunner.start(this.mainThread, Duration.ZERO);
    private final List<String> done = new ArrayList<>();

    @AfterEach
    void closeTheRunner() {
        this.tasks.close();
    }

    @Test
    void runsMainWorkAtTheNextTickInTheOrderItWasAskedFor() {
        this.tasks.main().run(() -> this.done.add("first"));
        this.tasks.main().run(() -> this.done.add("second"));
        assertEquals(List.of(), this.done);

        this.mainThread.tick(2);

        assertEquals(List.of("first", "second"), this.done);
    }

    @Test
    void runsWorkAskedForDuringATickAtTheNextOne() {
        this.tasks.main().run(() -> this.tasks.main().run(() -> this.done.add("nested")));

        this.mainThread.tick();
        assertEquals(List.of(), this.done);

        this.mainThread.tick();
        assertEquals(List.of("nested"), this.done);
    }

    @Test
    void waitsTheTicksItWasGiven() {
        this.tasks.main().later(5, () -> this.done.add("later"));

        this.mainThread.tick(4);
        assertEquals(List.of(), this.done);

        this.mainThread.tick(2);
        assertEquals(List.of("later"), this.done);
    }

    @Test
    void takesLaterInNoTickForTheNextOne() {
        this.tasks.main().later(0, () -> this.done.add("now"));

        this.mainThread.tick(2);

        assertEquals(List.of("now"), this.done);
    }

    @Test
    void repeatsFromTheNextTickAtItsPeriodEvenAPeriodLongerThanASecond() {
        AtomicInteger tick = new AtomicInteger();
        List<Integer> runs = new ArrayList<>();
        this.tasks.main().every(45, () -> runs.add(tick.get()));

        while (tick.incrementAndGet() <= 100) this.mainThread.tick();

        assertEquals(List.of(1, 46, 91), runs);
    }

    @Test
    void refusesTimesThatMakeNoSense() {
        assertThrows(IllegalArgumentException.class, () -> this.tasks.main().later(-1, () -> { }));
        assertThrows(IllegalArgumentException.class, () -> this.tasks.async().every(0, () -> { }));
    }

    @Test
    void forgetsATaskThatIsClosed() {
        Task once = this.tasks.main().run(() -> this.done.add("once"));
        Task repeated = this.tasks.main().every(1, () -> this.done.add("repeated"));
        this.mainThread.tick();

        once.close();
        repeated.close();
        repeated.close();
        this.mainThread.tick(3);

        assertEquals(List.of("once", "repeated"), this.done);
    }

    @Test
    void letsARepeatedTaskCloseItself() {
        List<Task> own = new ArrayList<>();
        own.add(this.tasks.main().every(1, () -> {
            this.done.add("run");
            if (this.done.size() == 2) own.getFirst().close();
        }));

        this.mainThread.tick(5);

        assertEquals(List.of("run", "run"), this.done);
    }

    @Test
    void doesNotRunATaskClosedEarlierInTheSameTick() {
        List<Task> next = new ArrayList<>();
        this.tasks.main().run(() -> next.forEach(Task::close));
        next.add(this.tasks.main().run(() -> this.done.add("once")));
        next.add(this.tasks.main().every(1, () -> this.done.add("repeated")));

        this.mainThread.tick(3);

        assertEquals(List.of(), this.done);
    }

    @Test
    void doesNotRunATaskWhoseOwnerIsClosedEarlierInTheSameTick() {
        OwnedTasks warps = this.tasks.ownedBy("warps");
        this.tasks.main().run(warps::close);
        warps.main().run(() -> this.done.add("once"));
        warps.main().every(1, () -> this.done.add("repeated"));

        this.mainThread.tick(3);

        assertEquals(List.of(), this.done);
    }

    @Test
    void logsWorkThatFailsAndGoesOn() {
        this.tasks.main().every(1, () -> {
            this.done.add("repeated");
            throw new IllegalStateException("broken task");
        });
        this.tasks.main().run(() -> this.done.add("next"));

        try (CapturedLogs logs = new CapturedLogs()) {
            this.mainThread.tick(2);

            assertEquals(List.of("repeated", "next", "repeated"), this.done);
            assertEquals(2, logs.linesWith("The task of " + TaskRunnerTest.class.getName() + " (the server's own) failed"));
        }
    }

    @Test
    void goesOnAfterWorkThatFailsWithAnError() {
        this.tasks.main().every(1, () -> {
            throw new AssertionError("broken task");
        });
        this.tasks.main().every(1, () -> this.done.add("next"));

        this.mainThread.tick(2);

        assertEquals(List.of("next", "next"), this.done);
    }

    @Test
    void stopsInTheMiddleOfATickWhenItIsClosed() {
        this.tasks.main().run(() -> {
            this.done.add("last");
            this.tasks.close();
        });
        this.tasks.main().run(() -> this.done.add("after the close"));
        this.tasks.ownedBy("warps").main().every(1, () -> this.done.add("after the close"));

        this.mainThread.tick();

        assertEquals(List.of("last"), this.done);
    }

    @Test
    void runsWorkOffTheMainThreadAtOnce() {
        CompletableFuture<Thread> thread = new CompletableFuture<>();

        this.tasks.async().run(() -> thread.complete(Thread.currentThread()));

        assertNotSame(Thread.currentThread(), thread.orTimeout(LONG_ENOUGH, TimeUnit.SECONDS).join());
    }

    @Test
    void countsTheTicksOfWorkOffTheMainThread() throws InterruptedException {
        Semaphore runs = new Semaphore(0);
        this.tasks.async().later(3, runs::release);

        this.mainThread.tick(2);
        assertEquals(0, runs.availablePermits());

        this.mainThread.tick();
        assertTrue(runs.tryAcquire(LONG_ENOUGH, TimeUnit.SECONDS));
    }

    @Test
    void skipsARunOffTheMainThreadWhileTheOneBeforeGoesOn() throws InterruptedException {
        Semaphore begun = new Semaphore(0);
        CountDownLatch release = new CountDownLatch(1);
        AtomicInteger atOnce = new AtomicInteger();
        AtomicInteger mostAtOnce = new AtomicInteger();
        this.tasks.async().every(1, () -> {
            mostAtOnce.accumulateAndGet(atOnce.incrementAndGet(), Math::max);
            begun.release();
            await(release);
            atOnce.decrementAndGet();
        });

        this.mainThread.tick();
        assertTrue(begun.tryAcquire(LONG_ENOUGH, TimeUnit.SECONDS));
        this.mainThread.tick(5);
        release.countDown();

        assertTrue(this.ticksUntil(begun), "it did not run again");
        assertEquals(1, mostAtOnce.get());
    }

    @Test
    void logsWorkThatFailsOffTheMainThreadAndRunsItAgain() {
        Semaphore runs = new Semaphore(0);
        this.tasks.async().every(1, () -> {
            runs.release();
            throw new IllegalStateException("broken task");
        });

        try (CapturedLogs logs = new CapturedLogs()) {
            assertTrue(this.ticksUntil(runs));
            assertTrue(this.ticksUntil(runs), "it did not run again");
            assertTrue(logs.text().contains("broken task"), logs.text());
        }
    }

    @Test
    void closesTheTasksOfOneOwnerAndNoOther() {
        OwnedTasks warps = this.tasks.ownedBy("warps");
        warps.main().every(1, () -> this.done.add("warps"));
        warps.main().later(2, () -> this.done.add("warps"));
        this.tasks.ownedBy("chat").main().run(() -> this.done.add("chat"));
        this.tasks.main().run(() -> this.done.add("server"));

        warps.close();
        this.mainThread.tick(3);

        assertEquals(List.of("chat", "server"), this.done);
    }

    @Test
    void doesNotLoseWorkAskedForAsyncJustBeforeItsOwnerStops() throws InterruptedException {
        OwnedTasks accounts = this.tasks.ownedBy("accounts");
        CountDownLatch saved = new CountDownLatch(1);

        accounts.async().run(saved::countDown);
        accounts.close();

        assertTrue(saved.await(LONG_ENOUGH, TimeUnit.SECONDS));
    }

    @Test
    void tellsWorkAskedForAfterItsOwnerStoppedAndDoesNotRunIt() {
        OwnedTasks warps = this.tasks.ownedBy("warps");
        warps.close();

        try (CapturedLogs logs = new CapturedLogs()) {
            warps.main().run(() -> this.done.add("late"));
            warps.async().run(() -> this.done.add("late"));
            this.mainThread.tick();
            this.tasks.close();

            assertEquals(List.of(), this.done);
            assertEquals(2, logs.linesWith("(warps) comes after the stop"));
        }
    }

    @Test
    void waitsAtTheEndForWhatIsRunning() throws InterruptedException {
        TaskRunner patient = TaskRunner.start(new FakeMainThread(), Duration.ofSeconds(LONG_ENOUGH));
        CountDownLatch begun = new CountDownLatch(1);
        CountDownLatch closing = new CountDownLatch(1);
        AtomicBoolean ended = new AtomicBoolean();
        Thread closer = Thread.currentThread();
        patient.async().run(() -> {
            begun.countDown();
            await(closing);
            // Ends only once it sees the runner wait for it. A runner that does not wait interrupts it instead.
            while (closer.getState() != Thread.State.TIMED_WAITING) {
                if (Thread.currentThread().isInterrupted()) return;
                Thread.onSpinWait();
            }
            ended.set(true);
        });
        assertTrue(begun.await(LONG_ENOUGH, TimeUnit.SECONDS));

        closing.countDown();
        patient.close();

        assertTrue(ended.get());
    }

    @Test
    void namesAndInterruptsAtTheEndWhatDoesNotEnd() throws InterruptedException {
        CountDownLatch begun = new CountDownLatch(1);
        CountDownLatch interrupted = new CountDownLatch(1);
        this.tasks.ownedBy("accounts").async().run(() -> {
            begun.countDown();
            try {
                new CountDownLatch(1).await();
            } catch (InterruptedException exception) {
                interrupted.countDown();
            }
        });
        assertTrue(begun.await(LONG_ENOUGH, TimeUnit.SECONDS));

        try (CapturedLogs logs = new CapturedLogs()) {
            this.tasks.close();

            assertEquals(1, logs.linesWith("The task of " + TaskRunnerTest.class.getName() + " (accounts) did not end"));
            assertTrue(interrupted.await(LONG_ENOUGH, TimeUnit.SECONDS));
        }
    }

    @Test
    void runsNothingOnceClosed() {
        List<Runnable> platform = new ArrayList<>();
        TaskRunner other = TaskRunner.start(work -> {
            platform.add(work);
            return () -> { };
        }, Duration.ZERO);
        other.main().every(1, () -> this.done.add("repeated"));

        try (CapturedLogs logs = new CapturedLogs()) {
            other.close();
            other.close();
            other.main().run(() -> this.done.add("late"));
            platform.getFirst().run();

            assertEquals(List.of(), this.done);
            assertEquals(1, logs.linesWith("comes after the stop"));
        }
    }

    /** Ticks until the work off the main thread has run once more: its last run may still be ending when a tick comes. */
    private boolean ticksUntil(Semaphore runs) {
        long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(LONG_ENOUGH);
        while (System.nanoTime() < limit) {
            this.mainThread.tick();
            if (runs.tryAcquire()) return true;
            Thread.onSpinWait();
        }
        return false;
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
