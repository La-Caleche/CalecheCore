package fr.lacaleche.core.redis.request;

import fr.lacaleche.core.redis.packet.Received;

import java.util.function.Consumer;

/** A request another server sent, to be answered with one of the two methods, now or later, from any thread. */
public final class Asked<A, P extends Record & Request<A>> {

    private final Received<P> received;
    private final Consumer<Answer<A>> reply;

    /** @param reply sends the answer to who asked */
    public Asked(Received<P> received, Consumer<Answer<A>> reply) {
        this.received = received;
        this.reply = reply;
    }

    public P packet() {
        return this.received.packet();
    }

    /** @see Received#from() */
    public String from() {
        return this.received.from();
    }

    public void accept(A answer) {
        this.reply.accept(Answer.accepted(answer));
    }

    /** @param reason said to who asked */
    public void reject(String reason) {
        this.reply.accept(Answer.rejected(reason));
    }
}
