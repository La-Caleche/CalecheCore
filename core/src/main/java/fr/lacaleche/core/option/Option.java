package fr.lacaleche.core.option;

import fr.lacaleche.core.event.Subscription;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** A value that staff change while the server runs. */
public final class Option<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(Option.class);

    private final String name;
    private final String owner;
    private final OptionKind<T> kind;
    private final OptionReach reach;
    private final OptionStore store;
    private final List<Listener<T>> listeners = new CopyOnWriteArrayList<>();

    private volatile T value;
    private volatile boolean closed;

    Option(String name, String owner, T otherwise, OptionKind<T> kind, OptionReach reach, OptionStore store) {
        this.name = name;
        this.owner = owner;
        this.kind = kind;
        this.reach = reach;
        this.store = store;
        this.value = this.keptOr(otherwise);
    }

    public String name() {
        return this.name;
    }

    /** The module that opened it, or an empty text for the server itself. */
    public String owner() {
        return this.owner;
    }

    public T value() {
        return this.value;
    }

    /** The value, as a command shows it and {@link #setText} reads it. */
    public String text() {
        return this.kind.writer().apply(this.value);
    }

    /** What a command can propose, empty when anything goes. */
    public List<String> suggestions() {
        return this.kind.suggestions();
    }

    /**
     * Changes the value now, keeps it for the next start, then tells the listeners when it is another one.
     *
     * @throws IllegalArgumentException when there is no value
     * @throws IllegalStateException    once the module that opened it is stopped
     */
    public void set(T newValue) {
        if (newValue == null) throw new IllegalArgumentException("The option %s needs a value".formatted(this.name));

        T before;
        synchronized (this) {
            if (this.closed) throw new IllegalStateException("The option %s cannot change: %s is stopped".formatted(this.name, this.owner));

            before = this.value;
            this.value = newValue;
            this.keep();
        }
        if (!newValue.equals(before)) this.listeners.forEach(this::tell);
    }

    /**
     * Changes the value from what someone typed.
     *
     * @throws IllegalArgumentException when the text does not fit, with what to write instead
     */
    public void setText(String text) {
        this.set(this.kind.reader().apply(text));
    }

    /**
     * Calls this when the value changes, on the thread that changes it, until it is closed or the option's module stops.
     * When it changes again meanwhile, a value may be told twice or not at all, and the last one told is the last value.
     */
    public synchronized Subscription onChange(Consumer<? super T> listener) {
        Listener<T> added = new Listener<>(this, listener);
        if (!this.closed) this.listeners.add(added);
        return added;
    }

    synchronized void close() {
        this.closed = true;
        this.listeners.forEach(Listener::close);
    }

    private T keptOr(T otherwise) {
        try {
            String kept = this.store.find(this.name, this.reach).orElse(null);
            return kept == null ? otherwise : this.kind.reader().apply(kept);
        } catch (RuntimeException exception) {
            LOGGER.warn("The option {} keeps its default, {}: what was kept cannot be read", this.name, otherwise, exception);
            return otherwise;
        }
    }

    private void keep() {
        try {
            this.store.save(this.name, this.reach, this.text());
        } catch (Throwable throwable) { // The value has changed: who listens to it must know.
            LOGGER.error("The option {} is now {}, but could not be kept for the next start", this.name, this.value, throwable);
        }
    }

    /** Tells it again when the value changed meanwhile: the thread that changed it may have been heard first. */
    private void tell(Listener<T> listener) {
        T told;
        do {
            if (listener.closed) return;

            told = this.value;
            try {
                listener.handler.accept(told);
            } catch (Throwable throwable) { // The next ones have nothing to do with it.
                LOGGER.error("{} failed on the option {}, the next ones run", listener.handler.getClass().getName(), this.name, throwable);
            }
        } while (!told.equals(this.value));
    }

    private static final class Listener<T> implements Subscription {

        private final Option<T> option;
        private final Consumer<? super T> handler;
        private volatile boolean closed;

        private Listener(Option<T> option, Consumer<? super T> handler) {
            this.option = option;
            this.handler = handler;
        }

        @Override
        public void close() {
            this.closed = true;
            this.option.listeners.remove(this);
        }
    }
}
