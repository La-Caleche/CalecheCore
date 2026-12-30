package fr.lacaleche.core.message;

import java.util.Optional;

/** A place that holds texts: the server's jar, a database. */
@FunctionalInterface
public interface MessageSource {

    /** The text of this key in this locale, as it was written, or nothing when this place does not hold it. */
    Optional<String> find(String locale, String key);
}
