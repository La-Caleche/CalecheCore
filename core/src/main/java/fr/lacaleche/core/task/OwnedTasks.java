package fr.lacaleche.core.task;

/** The tasks as one owner sees them, a module most of the time: closing them closes every task it asked for. */
public final class OwnedTasks implements Tasks, AutoCloseable {

    private final TaskRunner runner;
    private final String owner;
    private final TaskThread main;
    private final TaskThread async;
    private volatile boolean closed;

    OwnedTasks(TaskRunner runner, String owner) {
        this.runner = runner;
        this.owner = owner;
        this.main = runner.threadFor(this, false);
        this.async = runner.threadFor(this, true);
    }

    @Override
    public TaskThread main() {
        return this.main;
    }

    @Override
    public TaskThread async() {
        return this.async;
    }

    /** Forgets what waits for its tick. What has begun off the main thread goes to its end, and nothing waits for it. */
    @Override
    public void close() {
        this.closed = true;
        this.runner.forget(this);
    }

    boolean isClosed() {
        return this.closed;
    }

    @Override
    public String toString() {
        return this.owner;
    }
}
