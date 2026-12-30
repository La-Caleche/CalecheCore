package fr.lacaleche.core.module;

import fr.lacaleche.core.event.EventBus;
import fr.lacaleche.core.option.OptionRegistry;
import fr.lacaleche.core.task.TaskRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * The modules of a server, started in the order they are added and stopped in the other.
 * Its methods run on the main thread. A module that fails is logged, and never stops the others.
 */
public final class Modules {

    private static final Logger LOGGER = LoggerFactory.getLogger(Modules.class);

    private final EventBus events;
    private final TaskRunner tasks;
    private final OptionRegistry options;
    private final List<ModuleEntry> entries = new ArrayList<>();

    public Modules(EventBus events, TaskRunner tasks, OptionRegistry options) {
        this.events = events;
        this.tasks = tasks;
        this.options = options;
    }

    /**
     * Adds a module, not started yet.
     *
     * @param name what staff type to stop it and to start it again, in any case
     * @return the module, to say what it {@link ModuleEntry#needs needs} or that it is {@link ModuleEntry#locked locked}
     * @throws IllegalArgumentException when the name is taken
     */
    public ModuleEntry add(String name, Module module) {
        if (this.find(name).isPresent())
            throw new IllegalArgumentException("A module named %s is already added: give this one another name".formatted(name));

        ModuleEntry entry = new ModuleEntry(name, module);
        this.entries.add(entry);
        return entry;
    }

    /** Every module, in the order they were added. */
    public List<ModuleEntry> all() {
        return List.copyOf(this.entries);
    }

    public Optional<ModuleEntry> find(String name) {
        return this.entries.stream().filter(entry -> entry.isNamed(name)).findFirst();
    }

    /** Starts the server's modules. */
    public void startAll() {
        this.all().forEach(this::start);
    }

    /** Stops every module, the locked ones too: for the end of the server. */
    public void stopAll() {
        this.all().reversed().forEach(this::stop);
    }

    /**
     * Starts one module, unless it already is. The result is in its {@link ModuleEntry#state() state}.
     *
     * @throws IllegalArgumentException when no module has this name
     */
    public void start(String name) {
        this.start(this.require(name));
    }

    /**
     * Stops one module, and before it the ones that need it.
     *
     * @throws IllegalArgumentException when no module has this name
     * @throws IllegalStateException    when it is locked, or needed by one that is: nothing is stopped then
     */
    public void stop(String name) {
        this.stopWithDependents(this.require(name));
    }

    /**
     * Stops one module and the ones that need it, then starts them all again.
     *
     * @throws IllegalArgumentException when no module has this name
     * @throws IllegalStateException    when it is locked, or needed by one that is: nothing is stopped then
     */
    public void restart(String name) {
        ModuleEntry entry = this.require(name);
        List<ModuleEntry> stopped = this.stopWithDependents(entry);
        if (stopped.isEmpty()) this.start(entry);
        else stopped.forEach(this::start);
    }

    private void start(ModuleEntry entry) {
        if (entry.isStarted()) return;

        String obstacle = this.obstacleOf(entry);
        if (obstacle != null) {
            entry.fail(obstacle);
            LOGGER.error("Module {} does not start: {}", entry.name(), obstacle);
            return;
        }

        try {
            entry.open(new ModuleScope(entry.name(), this.events, this.tasks, this.options));
            LOGGER.info("Module {} started", entry.name());
        } catch (Throwable throwable) { // One module, whatever it does, never takes the others with it.
            entry.fail(describe(throwable));
            LOGGER.error("Module {} did not start, and what it had opened is closed", entry.name(), throwable);
        }
    }

    private void stop(ModuleEntry entry) {
        if (!entry.isStarted()) return;

        try {
            entry.close();
            LOGGER.info("Module {} stopped", entry.name());
        } catch (Throwable throwable) { // The others still have to stop.
            LOGGER.error("Module {} failed while it stopped, and what it had opened is closed all the same", entry.name(), throwable);
        }
    }

    /** @return the modules that were stopped, in the order to start them again */
    private List<ModuleEntry> stopWithDependents(ModuleEntry entry) {
        if (entry.isLocked()) throw new IllegalStateException("%s is locked: it stops with the server".formatted(entry.name()));
        if (!entry.isStarted()) return List.of();

        // Once through the list is enough: a module is added after the ones it needs.
        List<ModuleEntry> toStop = new ArrayList<>(List.of(entry));
        for (ModuleEntry other : this.entries) {
            if (!other.isStarted() || !other.needsOneOf(toStop)) continue;
            if (other.isLocked())
                throw new IllegalStateException("%s cannot stop: %s needs it, and is locked".formatted(entry.name(), other.name()));

            toStop.add(other);
        }
        toStop.reversed().forEach(this::stop);
        return toStop;
    }

    /** @return why the module cannot start, or null when nothing prevents it */
    private String obstacleOf(ModuleEntry entry) {
        List<ModuleEntry> before = this.entries.subList(0, this.entries.indexOf(entry));
        for (String needed : entry.needs()) {
            ModuleEntry need = this.find(needed).orElse(null);
            if (need == null) return "it needs %s, and no module has this name. There are: %s".formatted(needed, this.names());
            if (!before.contains(need)) return "it needs %s, which must be added before it".formatted(need.name());
            if (need.state() == ModuleState.FAILED) return "it needs %s, which failed: %s".formatted(need.name(), need.reason());
            if (!need.isStarted()) return "it needs %s, which is stopped".formatted(need.name());
        }
        return null;
    }

    private ModuleEntry require(String name) {
        return this.find(name).orElseThrow(() ->
                new IllegalArgumentException("No module is named %s. There are: %s".formatted(name, this.names())));
    }

    private String names() {
        return this.entries.stream().map(ModuleEntry::name).collect(Collectors.joining(", "));
    }

    private static String describe(Throwable throwable) {
        String type = throwable.getClass().getSimpleName();
        return throwable.getMessage() == null ? type : type + ": " + throwable.getMessage();
    }
}
