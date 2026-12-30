package fr.lacaleche.core.event;

/**
 * An event whose handlers can ask that what it announces does not happen.
 * A cancelled event still goes to the next handlers, which look at {@link #isCancelled()} if they care;
 * the code that called the event looks at it last.
 */
public interface Cancellable {

    boolean isCancelled();

    void setCancelled(boolean cancelled);
}
