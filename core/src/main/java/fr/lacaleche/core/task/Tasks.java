package fr.lacaleche.core.task;

/** Runs work later, again, or on another thread. */
public interface Tasks {

    /** The game's own thread: what reads or changes the game goes here, and must be short. */
    TaskThread main();

    /** Threads the game does not wait for: what waits for a file, a database or the network goes here. */
    TaskThread async();
}
