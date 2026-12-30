package fr.lacaleche.core.redis.request;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PendingRequestsTest {

    /** Kept, they would add up until the server stops. */
    @Test
    void forgetsARequestThatHasEnded() {
        try (PendingRequests requests = new PendingRequests(Duration.ofSeconds(10))) {
            CompletableFuture<Answer<String>> answer = requests.add("token", String.class, "proxy-1");
            assertEquals(String.class, requests.typeOf("token"));

            requests.answer("token", Answer.accepted("yes"));

            assertEquals(Answer.accepted("yes"), answer.join());
            assertNull(requests.typeOf("token"));
        }
    }
}
