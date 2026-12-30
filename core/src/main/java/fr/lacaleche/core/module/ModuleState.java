package fr.lacaleche.core.module;

public enum ModuleState {

    STOPPED,
    STARTED,
    /** It was asked to start and could not: {@link ModuleEntry#reason()} says why. */
    FAILED
}
