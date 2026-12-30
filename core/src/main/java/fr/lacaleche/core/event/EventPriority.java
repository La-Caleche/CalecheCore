package fr.lacaleche.core.event;

/** When a handler runs among the others of its event: {@link #LOWEST} first, {@link #MONITOR} last. */
public enum EventPriority {

    /** Runs first, so that the others can still change the outcome. */
    LOWEST,
    LOW,
    NORMAL,
    HIGH,
    /** Has the final say in what happens. */
    HIGHEST,
    /** Watches the outcome, and changes nothing. */
    MONITOR
}
