package fr.lacaleche.core.utils.seripet.exceptions;

import java.io.Serial;

public class SerializationException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 2454027562289361616L;

    public SerializationException(String message) {
        super(message);
    }

    public SerializationException(String message, Throwable cause) {
        super(message, cause);
    }

    public SerializationException(Throwable cause) {
        super(cause);
    }
}
