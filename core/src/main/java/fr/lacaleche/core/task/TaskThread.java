package fr.lacaleche.core.task;

/**
 * A place where work runs. Time is counted in ticks of the main thread, of which there are twenty a second.
 * Work that fails is logged; repeated work goes on all the same.
 */
public interface TaskThread {

    /** As soon as possible: at the next tick on the main thread, at once off it. */
    Task run(Runnable work);

    /** Once, in this number of ticks. */
    Task later(int ticks, Runnable work);

    /**
     * At the next tick, then again each time this number of ticks has passed.
     * Off the main thread, a run is skipped while the one before it goes on.
     */
    Task every(int ticks, Runnable work);
}
