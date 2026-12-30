package fr.lacaleche.core.redis.request;

/**
 * A packet that waits for an answer.
 *
 * @param <A> what the answer holds: a text, a record, or a list of them
 */
public interface Request<A> {

    /** What the request carries where the answer will be. Core 2 puts a text or the list to fill there. */
    default Object blank() {
        return null;
    }
}
