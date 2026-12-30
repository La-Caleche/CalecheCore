package fr.lacaleche.core.task;

/** Work that was asked for, until it is closed. */
@FunctionalInterface
public interface Task extends AutoCloseable {

    /** Forgets the runs to come. One that has begun goes to its end. Closing again does nothing. */
    @Override
    void close();
}
