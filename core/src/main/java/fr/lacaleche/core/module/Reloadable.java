package fr.lacaleche.core.module;

import java.util.concurrent.CompletableFuture;

/** A module that can read again what it holds without stopping: a locked one is reloaded in no other way. */
public interface Reloadable extends Module {

    /**
     * Called on the main thread while the module is started, and gives back at once: what is slow goes beside it. What the
     * module held serves until the new is whole, and stays when it cannot be read.
     *
     * @return done once the new serves, or failed
     */
    CompletableFuture<Void> reload();
}
