package fr.lacaleche.core.option;

import java.util.ArrayList;
import java.util.List;

/** The options as one owner sees them, a module most of the time: closing them closes the ones it opened. */
public final class OwnedOptions implements Options, AutoCloseable {

    private final OptionRegistry registry;
    private final String owner;
    private final List<Option<?>> opened = new ArrayList<>();
    private boolean closed;

    OwnedOptions(OptionRegistry registry, String owner) {
        this.registry = registry;
        this.owner = owner;
    }

    /** @throws IllegalStateException once closed: there is no value to give */
    @Override
    public synchronized <T> Option<T> open(String name, T otherwise, OptionKind<T> kind, OptionReach reach) {
        if (this.closed) throw new IllegalStateException("The option %s cannot be opened: %s is stopped".formatted(name, this.owner));

        Option<T> option = this.registry.open(this.owner, name, otherwise, kind, reach);
        this.opened.add(option);
        return option;
    }

    @Override
    public synchronized void close() {
        this.closed = true;
        this.opened.forEach(this.registry::close);
        this.opened.clear();
    }
}
