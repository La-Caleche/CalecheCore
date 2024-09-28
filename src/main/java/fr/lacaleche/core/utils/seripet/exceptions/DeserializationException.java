package fr.lacaleche.core.utils.seripet.exceptions;

import java.io.Serial;

public class DeserializationException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = -1557239657892480461L;

    public DeserializationException(String message) {
        super(message);
    }

    public DeserializationException(String message, Throwable cause) {
        super(message, cause);
    }

    public DeserializationException(Throwable cause) {
        super(cause);
    }
}
