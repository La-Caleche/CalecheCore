package fr.lacaleche.core.serial;

/** A value that cannot be written, or a text that cannot be read. The message says where and why. */
public class SerialException extends RuntimeException {

    public SerialException(String message) {
        super(message);
    }

    public SerialException(String message, Throwable cause) {
        super(message, cause);
    }
}
