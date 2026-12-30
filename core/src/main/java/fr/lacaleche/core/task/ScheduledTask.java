package fr.lacaleche.core.task;

final class ScheduledTask implements Task {

    /** Null for what the server itself asked for. */
    final OwnedTasks owner;
    final boolean async;
    /** In ticks, 0 for a task that runs once. */
    final int period;
    final Runnable work;
    /** Keeps the order of the tasks that share a tick. */
    final long order;
    /** Changes only under the runner's lock, while the task is out of its queue. */
    long dueTick;
    volatile boolean closed;

    private final TaskRunner runner;

    ScheduledTask(TaskRunner runner, OwnedTasks owner, boolean async, int period, Runnable work, long order) {
        this.runner = runner;
        this.owner = owner;
        this.async = async;
        this.period = period;
        this.work = work;
        this.order = order;
    }

    boolean isClosed() {
        return this.closed || this.owner != null && this.owner.isClosed();
    }

    long dueTick() {
        return this.dueTick;
    }

    long order() {
        return this.order;
    }

    @Override
    public void close() {
        this.runner.forget(this);
    }

    /** Names the class that wrote the work: Java names a lambda after it. */
    @Override
    public String toString() {
        String workClass = this.work.getClass().getName();
        int lambda = workClass.indexOf("$$Lambda");
        String writtenIn = lambda < 0 ? workClass : workClass.substring(0, lambda);
        return "The task of %s (%s)".formatted(writtenIn, this.owner == null ? "the server's own" : this.owner);
    }
}
