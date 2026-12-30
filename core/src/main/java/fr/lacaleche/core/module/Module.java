package fr.lacaleche.core.module;

/**
 * Something a server does, that can be stopped and started again while it runs.
 * Both methods run on the main thread.
 */
public interface Module {

    /**
     * Opens what the module needs, through the scope, which closes it when the module stops.
     * A start that throws is undone the same way: the module is failed, and the server goes on.
     *
     * @param scope a new one at each start
     */
    void start(ModuleScope scope) throws Exception;

    /** Says goodbye while everything the scope holds is still open. Not called after a start that failed. */
    default void stop() {
    }
}
