package fr.lacaleche.core.event;

import fr.lacaleche.core.listener.ListenerMethod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** The events of a server. Its entry class makes one, and a module receives its share of it. */
public final class EventBus implements Events {

    private static final Logger LOGGER = LoggerFactory.getLogger(EventBus.class);

    private final Map<Class<?>, List<Listener<?>>> listeners = new ConcurrentHashMap<>();

    @Override
    public <E> Subscription on(Class<E> type, EventPriority priority, Consumer<? super E> handler) {
        return this.listen(null, type, priority, handler);
    }

    @Override
    public boolean isHeard(Class<?> type) {
        return this.listeners.containsKey(type);
    }

    @Override
    public <E> E call(E event) {
        for (Listener<?> listener : this.listeners.getOrDefault(event.getClass(), List.of())) {
            listener.hear(event);
        }
        return event;
    }

    /** The same events, for one owner: closing them closes the handlers it gave, and no other. */
    public OwnedEvents ownedBy(String owner) {
        return new OwnedEvents(this, owner);
    }

    <E> Subscription listen(OwnedEvents owner, Class<E> type, EventPriority priority, Consumer<? super E> handler) {
        if (EventBus.isNeverCalled(type))
            throw new IllegalArgumentException("No event is exactly a %s, so this handler would never run. Listen to the class of the event itself."
                    .formatted(type.getSimpleName()));

        Listener<E> listener = new Listener<>(this, owner, type, priority, handler);
        this.listeners.merge(type, List.of(listener), EventBus::inOrder);
        return listener;
    }

    /** Whether no event is exactly of this class: a primitive type and an array are abstract too. */
    static boolean isNeverCalled(Class<?> type) {
        return type == Object.class || Modifier.isAbstract(type.getModifiers());
    }

    void forget(OwnedEvents owner) {
        for (Class<?> type : this.listeners.keySet()) {
            this.remove(type, listener -> listener.owner == owner);
        }
    }

    /** The lists are never changed, only replaced: a call that is going on keeps the one it started with. */
    private static List<Listener<?>> inOrder(List<Listener<?>> present, List<Listener<?>> added) {
        List<Listener<?>> all = new ArrayList<>(present);
        all.addAll(added);
        all.sort(Comparator.comparing(listener -> listener.priority));
        return List.copyOf(all);
    }

    private void remove(Class<?> type, Predicate<Listener<?>> gone) {
        this.listeners.computeIfPresent(type, (key, present) -> {
            List<Listener<?>> kept = new ArrayList<>();
            for (Listener<?> listener : present) {
                if (gone.test(listener)) listener.closed = true;
                else kept.add(listener);
            }
            return kept.isEmpty() ? null : List.copyOf(kept);
        });
    }

    private static final class Listener<E> implements Subscription {

        private final EventBus bus;
        private final OwnedEvents owner;
        private final Class<E> type;
        private final EventPriority priority;
        private final Consumer<? super E> handler;
        private volatile boolean closed;

        private Listener(EventBus bus, OwnedEvents owner, Class<E> type, EventPriority priority, Consumer<? super E> handler) {
            this.bus = bus;
            this.owner = owner;
            this.type = type;
            this.priority = priority;
            this.handler = handler;
        }

        private void hear(Object event) {
            if (this.closed) return;

            try {
                this.handler.accept(this.type.cast(event));
            } catch (Throwable throwable) { // The next ones have nothing to do with it.
                LOGGER.error("{} failed on a {}, the next ones run", ListenerMethod.nameOf(this.handler), this.type.getSimpleName(), throwable);
            }
        }

        @Override
        public void close() {
            this.bus.remove(this.type, listener -> listener == this);
        }
    }
}
