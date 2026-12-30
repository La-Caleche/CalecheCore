package fr.lacaleche.core.task;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Runs the tasks of a server. Its entry class starts one, and closes it once the modules are stopped. */
public final class TaskRunner implements Tasks, AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(TaskRunner.class);

    private final Duration patience;
    private final ExecutorService asyncThreads = Executors.newThreadPerTaskExecutor(Thread.ofVirtual().name("caleche-task-", 0).factory());
    private final Queue<ScheduledTask> scheduled = new PriorityQueue<>(
            Comparator.comparingLong(ScheduledTask::dueTick).thenComparingLong(ScheduledTask::order));
    private final Set<ScheduledTask> runningAsync = ConcurrentHashMap.newKeySet();
    private final TaskThread main = this.threadFor(null, false);
    private final TaskThread async = this.threadFor(null, true);

    private AutoCloseable ticking;
    private long tick;
    private long nextOrder;
    private volatile boolean closed;

    private TaskRunner(Duration patience) {
        this.patience = patience;
    }

    /** @param patience how long {@link #close()} waits for the work that is running off the main thread */
    public static TaskRunner start(MainThread mainThread, Duration patience) {
        TaskRunner runner = new TaskRunner(patience);
        runner.ticking = mainThread.onTick(runner::tick);
        return runner;
    }

    @Override
    public TaskThread main() {
        return this.main;
    }

    @Override
    public TaskThread async() {
        return this.async;
    }

    /** The same tasks, for one owner: closing them closes what it asked for, and nothing else. */
    public OwnedTasks ownedBy(String owner) {
        return new OwnedTasks(this, owner);
    }

    /** Forgets what is to come, waits for what is running off the main thread, then names and interrupts what did not end. */
    @Override
    public void close() {
        synchronized (this) {
            if (this.closed) return;

            this.closed = true;
            this.scheduled.clear();
        }
        this.stopTicking();
        this.asyncThreads.shutdown();

        try {
            if (this.asyncThreads.awaitTermination(this.patience.toMillis(), TimeUnit.MILLISECONDS)) return;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
        for (ScheduledTask task : this.runningAsync) {
            LOGGER.warn("{} did not end in {} s: it is interrupted", task, this.patience.toSeconds());
        }
        this.asyncThreads.shutdownNow();
    }

    TaskThread threadFor(OwnedTasks owner, boolean async) {
        return new RunnerThread(this, owner, async);
    }

    synchronized void forget(ScheduledTask task) {
        task.closed = true;
        this.scheduled.remove(task);
    }

    synchronized void forget(OwnedTasks owner) {
        this.scheduled.removeIf(task -> task.owner == owner);
    }

    private synchronized Task schedule(OwnedTasks owner, boolean async, int delay, int period, Runnable work) {
        ScheduledTask task = new ScheduledTask(this, owner, async, period, work, this.nextOrder++);
        if (this.closed || task.isClosed()) {
            LOGGER.warn("{} comes after the stop: it does not run", task);
            return task;
        }
        if (async && delay == 0 && period == 0) {
            this.launchAsync(task);
            return task;
        }
        task.dueTick = this.tick + Math.max(1, delay);
        this.scheduled.add(task);
        return task;
    }

    private void tick() {
        for (ScheduledTask task : this.takeDue()) {
            if (this.closed) return;
            if (task.isClosed()) continue;

            if (task.async) this.launchAsync(task);
            else this.perform(task);
        }
    }

    private synchronized List<ScheduledTask> takeDue() {
        this.tick++;
        List<ScheduledTask> due = new ArrayList<>();
        while (!this.scheduled.isEmpty() && this.scheduled.peek().dueTick <= this.tick) {
            due.add(this.scheduled.remove());
        }
        for (ScheduledTask task : due) {
            if (task.period == 0) continue;

            task.dueTick = this.tick + task.period;
            this.scheduled.add(task);
        }
        return due;
    }

    private synchronized void launchAsync(ScheduledTask task) {
        if (this.closed || !this.runningAsync.add(task)) return;

        this.asyncThreads.execute(() -> {
            try {
                this.perform(task);
            } finally {
                this.runningAsync.remove(task);
            }
        });
    }

    private void perform(ScheduledTask task) {
        try {
            task.work.run();
        } catch (Throwable throwable) { // The platform's tick runs this: it would end there, with the other tasks.
            LOGGER.error("{} failed{}", task, task.period == 0 ? "" : ": it runs again at its next turn", throwable);
        }
    }

    private void stopTicking() {
        try {
            this.ticking.close();
        } catch (Exception exception) {
            LOGGER.error("The platform did not stop the ticks of the tasks", exception);
        }
    }

    private record RunnerThread(TaskRunner runner, OwnedTasks owner, boolean async) implements TaskThread {

        @Override
        public Task run(Runnable work) {
            return this.runner.schedule(this.owner, this.async, 0, 0, work);
        }

        @Override
        public Task later(int ticks, Runnable work) {
            if (ticks < 0) throw new IllegalArgumentException("later(%d): a task cannot run in the past, write 0 or more".formatted(ticks));

            return this.runner.schedule(this.owner, this.async, ticks, 0, work);
        }

        @Override
        public Task every(int ticks, Runnable work) {
            if (ticks < 1) throw new IllegalArgumentException("every(%d): write 1 or more, 1 being each tick".formatted(ticks));

            return this.runner.schedule(this.owner, this.async, 0, ticks, work);
        }
    }
}
