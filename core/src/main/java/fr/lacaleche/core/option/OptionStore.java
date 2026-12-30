package fr.lacaleche.core.option;

import java.util.Optional;

/**
 * Keeps the options that staff changed, as text, for the next start.
 * A store that fails throws what it likes: the failure is logged, and the option holds until the server ends.
 */
public interface OptionStore {

    /** What was kept, or nothing while the option was never changed. */
    Optional<String> find(String name, OptionReach reach);

    /** Runs on the thread that changes the option, often the main one: a slow store works on another. */
    void save(String name, OptionReach reach, String text);
}
