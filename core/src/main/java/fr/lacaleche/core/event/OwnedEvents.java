package fr.lacaleche.core.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Consumer;

/** The events as one owner sees them, a module most of the time: closing them closes every handler it gave. */
public final class OwnedEvents implements Events, AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(OwnedEvents.class);

    private final EventBus bus;
    private final String owner;
    private boolean closed;

    OwnedEvents(EventBus bus, String owner) {
        this.bus = bus;
        this.owner = owner;
    }

    @Override
    public synchronized <E> Subscription on(Class<E> type, EventPriority priority, Consumer<? super E> handler) {
        if (this.closed) {
            LOGGER.warn("{} is stopped: the handler of {} it has just given is closed at once", this.owner, type.getSimpleName());
            return () -> { };
        }
        return this.bus.listen(this, type, priority, handler);
    }

    @Override
    public boolean isHeard(Class<?> type) {
        return this.bus.isHeard(type);
    }

    @Override
    public <E> E call(E event) {
        return this.bus.call(event);
    }

    @Override
    public synchronized void close() {
        this.closed = true;
        this.bus.forget(this);
    }
}
