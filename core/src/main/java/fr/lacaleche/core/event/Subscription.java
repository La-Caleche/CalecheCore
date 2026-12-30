package fr.lacaleche.core.event;

import java.util.List;

/** What listens to something, until it is closed. */
@FunctionalInterface
public interface Subscription extends AutoCloseable {

    /** Stops listening, a call that is going on included. Closing again does nothing. */
    @Override
    void close();

    /** Several as one: closing it closes them all. */
    static Subscription all(List<Subscription> several) {
        List<Subscription> all = List.copyOf(several);
        return () -> all.forEach(Subscription::close);
    }
}
