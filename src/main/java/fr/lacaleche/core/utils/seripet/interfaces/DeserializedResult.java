package fr.lacaleche.core.utils.seripet.interfaces;

import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;

public interface DeserializedResult<T> {

    T get();

    void log();

    String asStringTree();

    boolean succeeded();

    boolean failed();

    DeserializationException getException();

}
