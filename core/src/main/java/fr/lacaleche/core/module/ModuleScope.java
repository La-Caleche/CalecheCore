package fr.lacaleche.core.module;

import fr.lacaleche.core.event.EventBus;
import fr.lacaleche.core.event.Events;
import fr.lacaleche.core.event.OwnedEvents;
import fr.lacaleche.core.option.OptionRegistry;
import fr.lacaleche.core.option.Options;
import fr.lacaleche.core.option.OwnedOptions;
import fr.lacaleche.core.task.OwnedTasks;
import fr.lacaleche.core.task.TaskRunner;
import fr.lacaleche.core.task.Tasks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * What a module opened since it started. All of it is closed when the module stops, except the work that has begun off
 * the main thread, which goes to its end: see {@link #tasks()}.
 */
public final class ModuleScope {

    private static final Logger LOGGER = LoggerFactory.getLogger(ModuleScope.class);

    private final String module;
    private final OwnedEvents events;
    private final OwnedTasks tasks;
    private final OwnedOptions options;
    private final Deque<AutoCloseable> owned = new ArrayDeque<>();
    private boolean closed;

    ModuleScope(String module, EventBus events, TaskRunner tasks, OptionRegistry options) {
        this.module = module;
        this.events = events.ownedBy(module);
        this.tasks = tasks.ownedBy(module);
        this.options = options.ownedBy(module);
    }

    /** The server's events. What this module listens to is closed with it. */
    public Events events() {
        return this.events;
    }

    /**
     * The server's tasks. What this module asks for is closed with it, and the runs to come are forgotten.
     * Work that has begun on {@link Tasks#async()} can outlive the module, for the main thread would freeze if it waited:
     * let it hand its result to {@link Tasks#main()}, which runs nothing once the module is stopped.
     */
    public Tasks tasks() {
        return this.tasks;
    }

    /** The server's options. What this module opens is closed with it, listeners included. */
    public Options options() {
        return this.options;
    }

    /**
     * Closes this when the module stops, the last one given first, once its events and its tasks are closed.
     * Given after the stop, it is closed at once.
     *
     * @return what was given
     */
    public <T extends AutoCloseable> T own(T closeable) {
        synchronized (this) {
            if (!this.closed) {
                this.owned.push(closeable);
                return closeable;
            }
        }
        LOGGER.warn("{} is stopped: the {} it has just opened is closed at once", this.module, closeable.getClass().getSimpleName());
        this.close(closeable);
        return closeable;
    }

    /** Events, tasks and options go first: nothing starts in the module any more while what it owns is closed. */
    void close() {
        this.events.close();
        this.tasks.close();
        this.options.close();

        AutoCloseable last;
        while ((last = this.takeLast()) != null) {
            this.close(last);
        }
    }

    private synchronized AutoCloseable takeLast() {
        this.closed = true;
        return this.owned.poll();
    }

    private void close(AutoCloseable closeable) {
        try {
            closeable.close();
        } catch (Throwable throwable) { // What is left would stay open for ever.
            LOGGER.error("{}: a {} did not close, the rest is closed all the same", this.module, closeable.getClass().getSimpleName(), throwable);
        }
    }
}
