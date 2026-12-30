package fr.lacaleche.core.debug;

import org.slf4j.event.Level;

/**
 * What a server shows to who develops it. Its entry class makes one, and gives it to the database, to Redis, and to whatever else
 * has something to show.
 *
 * <p>A production server never shows more, even switched on: a query can hold what is private, as the address of a player.
 */
public final class DebugMode {

    private final boolean dev;
    private volatile boolean on;

    /**
     * Off until someone switches it on.
     *
     * @param dev true on a developer's computer: {@code dev} in {@code caleche.yml}
     */
    public DebugMode(boolean dev) {
        this.dev = dev;
    }

    public boolean isDev() {
        return this.dev;
    }

    public boolean isOn() {
        return this.on;
    }

    public void set(boolean newOn) {
        this.on = newOn;
    }

    /** Whether the details are shown too: it is on, and this is no production server. */
    public boolean showsDetails() {
        return this.dev && this.on;
    }

    /** Of the lines a developer always reads, as a query: INFO for them. Elsewhere DEBUG, which stays out of the consoles. */
    public Level level() {
        return this.dev ? Level.INFO : Level.DEBUG;
    }

    /** Of the lines they only read when they ask for them, as a packet: INFO while {@link #showsDetails}, or DEBUG. */
    public Level detailLevel() {
        return this.showsDetails() ? Level.INFO : Level.DEBUG;
    }
}
