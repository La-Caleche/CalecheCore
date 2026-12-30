package fr.lacaleche.core.task;

/** The thread a platform runs its game on, twenty ticks a second. Each platform gives its own. */
@FunctionalInterface
public interface MainThread {

    /** Runs the work on this thread at each tick, until what it returns is closed. */
    AutoCloseable onTick(Runnable work);
}
