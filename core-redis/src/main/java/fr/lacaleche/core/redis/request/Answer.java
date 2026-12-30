package fr.lacaleche.core.redis.request;

/**
 * What came back from a request.
 *
 * @param value  what was asked, null unless accepted
 * @param reason why not, null when accepted: the other server's words when it refused, ours when its answer is missing
 */
public record Answer<A>(Outcome outcome, A value, String reason) {

    public static <A> Answer<A> accepted(A value) {
        return new Answer<>(Outcome.ACCEPTED, value, null);
    }

    public static <A> Answer<A> rejected(String reason) {
        return new Answer<>(Outcome.REJECTED, null, reason);
    }

    public static <A> Answer<A> missing(String reason) {
        return new Answer<>(Outcome.MISSING, null, reason);
    }

    public boolean isAccepted() {
        return this.outcome == Outcome.ACCEPTED;
    }

    /** {@code MISSING}: nothing came in time, what came could not be read, or this server stops. The reason says which. */
    public enum Outcome { ACCEPTED, REJECTED, MISSING }
}
