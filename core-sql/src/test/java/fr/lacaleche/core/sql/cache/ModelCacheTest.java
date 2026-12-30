package fr.lacaleche.core.sql.cache;

import fr.lacaleche.core.sql.fixture.Receipt;
import fr.lacaleche.core.sql.fixture.Warp;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.Entity;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Timer;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModelCacheTest {

    private static final long LONG_AFTER = 60_000;

    private final ModelCache cache = new ModelCache();
    private final Warp warp = new Warp("spawn", "build-1");

    @Test
    void aModelLeavesOnceItsTimeIsOver() throws InterruptedException {
        this.cache.add(this.warp);

        this.cache.expireIn(this.warp, 1);

        ModelCacheTest.waitForExpiries();
        assertFalse(this.cache.contains(this.warp));
    }

    @Test
    void aModelCanRefuseToLeave() throws InterruptedException {
        Warp kept = new Warp("kept", "build-1");
        this.cache.add(kept);

        this.cache.expireIn(kept, 1);

        ModelCacheTest.waitForExpiries();
        assertTrue(this.cache.contains(kept));
    }

    /** The thread of a cancelled expiry ends without its time being over. */
    @Test
    void aCancelledExpiryEnds() throws InterruptedException {
        this.cache.add(this.warp);

        Timer expiry = this.cache.expireIn(this.warp, LONG_AFTER);
        this.cache.cancel(expiry);

        ModelCacheTest.waitForExpiries();
        assertTrue(this.cache.contains(this.warp));
    }

    @Test
    void clearingEndsEveryExpiry() throws InterruptedException {
        this.cache.add(this.warp);
        this.cache.expireIn(this.warp, LONG_AFTER);
        this.cache.expireIn(this.warp, LONG_AFTER);

        this.cache.clear();

        ModelCacheTest.waitForExpiries();
        assertFalse(this.cache.contains(this.warp));
    }

    @Test
    void clearingEndsEveryExpiryWhenAModelFailsToLeave() throws InterruptedException {
        Stubborn stubborn = new Stubborn();
        this.cache.add(stubborn);
        this.cache.expireIn(stubborn, LONG_AFTER);

        assertThrows(IllegalStateException.class, this.cache::clear);

        ModelCacheTest.waitForExpiries();
    }

    @Test
    void anExpiryDoesNotKeepTheServerFromStopping() {
        Timer expiry = this.cache.expireIn(this.warp, LONG_AFTER);

        assertTrue(ModelCacheTest.expiries().stream().allMatch(Thread::isDaemon));
        this.cache.cancel(expiry);
    }

    @Test
    void eachTableHasItsModels() {
        this.cache.add(this.warp);

        assertTrue(this.cache.get(Receipt.class).isEmpty());
        assertFalse(this.cache.get(Warp.class).isEmpty());
    }

    private static void waitForExpiries() throws InterruptedException {
        for (Thread thread : ModelCacheTest.expiries()) {
            thread.join(LONG_AFTER / 6);
            assertFalse(thread.isAlive(), "an expiry still waits");
        }
    }

    private static List<Thread> expiries() {
        return Thread.getAllStackTraces().keySet().stream().filter(thread -> thread.getName().equals("sql-expiry")).toList();
    }

    @Entity("stubborn")
    private static final class Stubborn extends SqlModel {

        @Override
        public boolean expire() {
            throw new IllegalStateException("The player is gone");
        }
    }
}
