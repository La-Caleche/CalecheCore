package fr.lacaleche.core.module;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** A module as a server knows it: its name, what it needs, and how it goes. */
public final class ModuleEntry {

    private final String name;
    private final Module module;
    private final List<String> needs = new ArrayList<>();
    private boolean locked;
    private ModuleScope scope;
    private volatile ModuleState state = ModuleState.STOPPED;
    private volatile String reason = "";

    ModuleEntry(String name, Module module) {
        this.name = name;
        this.module = module;
    }

    /** Names the modules that must be started for this one to start. They are added before it. */
    public ModuleEntry needs(String... names) {
        this.needs.addAll(List.of(names));
        return this;
    }

    /** Says, once and for all as {@link #needs} does, that this module stops only with the server. {@link #isLocked()} tells it. */
    public ModuleEntry locked() {
        this.locked = true;
        return this;
    }

    public String name() {
        return this.name;
    }

    public ModuleState state() {
        return this.state;
    }

    /** Why the module is {@link ModuleState#FAILED}, empty in any other state. */
    public String reason() {
        return this.reason;
    }

    public boolean isLocked() {
        return this.locked;
    }

    /** What reloads the module without stopping it, for one that can. */
    public Optional<Reloadable> reloadable() {
        return this.module instanceof Reloadable reloadable ? Optional.of(reloadable) : Optional.empty();
    }

    boolean isStarted() {
        return this.state == ModuleState.STARTED;
    }

    List<String> needs() {
        return this.needs;
    }

    boolean needsOneOf(List<ModuleEntry> others) {
        return this.needs.stream().anyMatch(need -> others.stream().anyMatch(other -> other.isNamed(need)));
    }

    boolean isNamed(String otherName) {
        return this.name.equalsIgnoreCase(otherName);
    }

    /** Leaves nothing open when it throws. */
    void open(ModuleScope newScope) throws Exception {
        boolean started = false;
        try {
            this.module.start(newScope);
            started = true;
        } finally {
            if (!started) newScope.close();
        }
        this.scope = newScope;
        this.become(ModuleState.STARTED, "");
    }

    /** Closes everything even when it throws. Stopped from its first line: a module that stops itself meanwhile does it once. */
    void close() {
        ModuleScope lastScope = this.scope;
        this.scope = null;
        this.become(ModuleState.STOPPED, "");
        try {
            this.module.stop();
        } finally {
            lastScope.close();
        }
    }

    void fail(String why) {
        this.become(ModuleState.FAILED, why);
    }

    private void become(ModuleState newState, String newReason) {
        this.reason = newReason;
        this.state = newState;
    }
}
