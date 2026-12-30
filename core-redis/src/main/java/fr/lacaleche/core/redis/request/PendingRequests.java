package fr.lacaleche.core.redis.request;

import java.lang.reflect.Type;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/** The requests that wait for their answer. Each one ends: with its answer, after a time, or when this is closed. */
public final class PendingRequests implements AutoCloseable {

    private final Map<String, Pending> pending = new ConcurrentHashMap<>();
    private final Duration patience;
    private volatile boolean closed;

    public PendingRequests(Duration patience) {
        this.patience = patience;
    }

    /**
     * @param token what the answer will come back with
     * @param type  what the answer holds
     * @param asked who was asked, for the message when nobody answers
     */
    public <A> CompletableFuture<Answer<A>> add(String token, Type type, String asked) {
        CompletableFuture<Answer<A>> answer = new CompletableFuture<>();
        this.pending.put(token, new Pending(type, value -> answer.complete(typed(value))));
        // Looked at after the request is there to be found: close() ends it, or this does.
        if (this.closed) answer.complete(stopping());

        Answer<A> late = Answer.missing("No answer from %s after %d s".formatted(asked, this.patience.toSeconds()));
        answer.completeOnTimeout(late, this.patience.toNanos(), TimeUnit.NANOSECONDS);
        answer.whenComplete((ignored, failure) -> this.pending.remove(token));
        return answer;
    }

    /** @return what the answer holds, null when nobody waits for it, or not any more */
    public Type typeOf(String token) {
        Pending request = this.pending.get(token);
        return request == null ? null : request.type();
    }

    public void answer(String token, Answer<?> answer) {
        Pending request = this.pending.get(token);
        if (request != null) request.end().accept(answer);
    }

    /** Ends every request, and the ones that are still to come. */
    @Override
    public void close() {
        this.closed = true;
        this.pending.values().forEach(request -> request.end().accept(stopping()));
    }

    private static <A> Answer<A> stopping() {
        return Answer.missing("This server stops");
    }

    @SuppressWarnings("unchecked") // Its value was read as the type the request declares.
    private static <A> Answer<A> typed(Answer<?> answer) {
        return (Answer<A>) answer;
    }

    private record Pending(Type type, Consumer<Answer<?>> end) {
    }
}
