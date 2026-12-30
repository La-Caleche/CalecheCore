package fr.lacaleche.core.sql;

import fr.lacaleche.core.sql.fixture.FakeMySql;
import fr.lacaleche.core.sql.fixture.Owner;
import fr.lacaleche.core.sql.fixture.TracedModel;
import fr.lacaleche.core.sql.fixture.Warp;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.Where;
import fr.lacaleche.core.sql.morph.parser.Parser;
import fr.lacaleche.core.sql.morph.query.Query;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What a model that was read remembers of its row, and what the cache keeps of it. Core 2.0.9 did each of these otherwise. */
class ReadingTest {

    private static final Timestamp MADE = Timestamp.valueOf("2024-03-01 10:00:00");
    private static final String WARP = "SELECT * FROM warps WHERE id = ?";
    private static final String OWNER = "SELECT * FROM owners WHERE id = ?";

    private final FakeMySql mysql = new FakeMySql();
    private final Database database = FakeDatabase.open(this.mysql);

    @AfterEach
    void close() {
        this.database.close();
    }

    /** Core 2 wrote nothing here, and said nothing: a ban without an end, read again, could not be ended. */
    @Test
    void savesAFieldThatTheRowLeftEmpty() {
        this.answerWarp("spawn", 3, null);
        this.readWarp();
        Warp again = this.readWarp();
        Owner owner = this.database.insert(new Owner("Lea"));
        this.mysql.forget();

        again.setOwner(owner);

        assertTrue(this.updated());
        assertTrue(this.mysql.lines().getFirst().contains("`owner_id` = ?"));
    }

    @Test
    void aNumberTheRowLeavesEmptyIsNotAChange() {
        this.answerWarp("spawn", null, null);
        this.readWarp();
        Warp again = this.readWarp();
        this.mysql.forget();

        again.save();
        assertEquals(List.of(), this.mysql.lines());

        again.setVisits(5);
        assertTrue(this.updated());
    }

    @Test
    void anOwnerTakenAwayElsewhereIsNotAChange() {
        this.answerOwner();
        this.answerWarp("spawn", 3, 7);
        Warp warp = this.readWarp();
        this.answerWarp("spawn", 3, null);
        warp.refresh();
        this.mysql.forget();

        warp.save();

        assertEquals(List.of(), this.mysql.lines());
    }

    /** Named "kept": it refuses to leave the cache when it is asked. */
    @Test
    void aModelWhoseOwnerCannotBeReadIsReadAgain() {
        this.answerWarp("kept", 3, 7);
        this.mysql.fail(OWNER, "Communications link failure");
        assertThrows(RuntimeException.class, this::readWarp);

        this.answerOwner();
        Warp warp = this.database.filter(Warp.class).cache(cached -> cached.getId() == 4).sql(sql -> sql.where(new Where("id", 4))).getOne();

        assertEquals("Ada", warp.getOwner().getName());
    }

    @Test
    void aRefreshThatFailsLeavesTheModelInTheCache() {
        this.answerOwner();
        this.answerWarp("spawn", 3, 7);
        Warp warp = this.readWarp();
        Owner owner = warp.getOwner();
        this.answerWarp("spawn", 3, 8);
        this.mysql.fail(OWNER, "Communications link failure");

        assertThrows(RuntimeException.class, warp::refresh);

        assertSame(warp, this.database.cache().get(Warp.class).iterator().next());
        assertSame(owner, warp.getOwner());
    }

    @Test
    void aSecondReadThatFailsLeavesTheFirstModelInTheCache() {
        this.answerWarp("spawn", 3, null);
        Warp first = this.readWarp();
        this.answerWarp("spawn", 3, 7);
        this.mysql.fail(OWNER, "Communications link failure");

        assertThrows(RuntimeException.class, this::readWarp);

        assertSame(first, this.database.cache().get(Warp.class).iterator().next());
    }

    @Test
    void aModelThatRefusesWhatItWasReadWithIsNotKept() {
        this.answerWarp("spawn", 3, null);
        TracedModel.traceTo(line -> {
            if (line.startsWith("loaded")) throw new IllegalStateException("not whole");
        });
        try {
            assertThrows(RuntimeException.class, this::readWarp);
        } finally {
            TracedModel.traceTo(line -> { });
        }

        assertTrue(this.database.cache().get(Warp.class).isEmpty());
    }

    @Test
    void aModelWhoseReadingMeetsAnErrorIsNotKept() {
        this.answerWarp("spawn", 3, null);
        TracedModel.traceTo(line -> {
            if (line.startsWith("loaded")) throw new NoClassDefFoundError("com/example/Library");
        });
        try {
            assertThrows(NoClassDefFoundError.class, this::readWarp);
        } finally {
            TracedModel.traceTo(line -> { });
        }

        assertTrue(this.database.cache().get(Warp.class).isEmpty());
    }

    /** Its columns that were not read would be written empty. */
    @Test
    void aModelThatCouldNotBeReadWholeIsNotWritten() {
        this.mysql.answer(WARP, List.of(4), FakeMySql.row("id", 4, "name", "spawn", "owner_id", null));
        Warp warp = this.readWarp();
        assertEquals("spawn", warp.getName());
        this.mysql.forget();

        IllegalStateException refused = assertThrows(IllegalStateException.class, () -> warp.setName("lobby"));
        assertTrue(refused.getMessage().startsWith("The Warp #4 is not saved"), refused.getMessage());
        assertTrue(refused.getMessage().contains("refresh()"), refused.getMessage());
        assertEquals(List.of(), this.mysql.lines());

        this.answerWarp("spawn", 3, null);
        warp.refresh();
        warp.setName("lobby");
        assertTrue(this.updated());
    }

    @Test
    void aRowThatCannotBeReadWholeDoesNotHideTheOthers() {
        this.mysql.answer("SELECT * FROM warps", List.of(),
                FakeMySql.row("id", 4, "name", "spawn", "owner_id", null),
                FakeMySql.row("id", 5, "name", "mine", "host", "build-1", "visits", 3, "is_public", true, "opened", MADE,
                        "owner_id", null, "created_at", MADE, "updated_at", MADE));

        List<Warp> warps = this.database.<Warp>filter(Warp.class).getAll().sorted(Comparator.comparing(Warp::getId)).toList();

        assertEquals(List.of("spawn", "mine"), warps.stream().map(Warp::getName).toList());
        assertThrows(IllegalStateException.class, () -> warps.getFirst().setVisits(5));
        warps.getLast().setVisits(5);
        assertTrue(this.updated());
    }

    /** As the README searches. Kept, it would be found there for ever, and never be written again. */
    @Test
    void aModelThatCouldNotBeReadWholeIsReadAgainByTheNextSearch() {
        this.mysql.answer(WARP, List.of(4), FakeMySql.row("id", 4, "name", "spawn", "owner_id", null));
        this.readWarp();
        this.answerWarp("spawn", 3, null);

        Warp again = this.database.<Warp>filter(Warp.class)
                .cache(cached -> cached.getId() == 4)
                .sql(sql -> sql.where(new Where("id", 4)))
                .getOne();
        again.setVisits(5);

        assertTrue(this.updated());
    }

    @Test
    void theDatastoreDoesNotWriteAModelThatCouldNotBeReadWhole() {
        this.mysql.answer(WARP, List.of(4), FakeMySql.row("id", 4, "name", "spawn", "owner_id", null));
        Warp warp = this.readWarp();

        assertThrows(IllegalStateException.class, () -> this.database.datastore().save(warp));
        assertThrows(IllegalStateException.class, () -> this.database.datastore().insert(warp));

        assertFalse(this.updated());
    }

    /** It is in the cache as soon as its id is read, where another thread can find it. */
    @Test
    void aModelIsNotWrittenWhileItIsRead() {
        List<String> refused = new ArrayList<>();
        this.database.addParser(new Parser() {
            @Override
            public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) {
                refused.add(assertThrows(IllegalStateException.class, model::save).getMessage());
            }
        }, 0);
        this.answerWarp("spawn", 3, null);

        this.readWarp();

        assertEquals(1, refused.size());
        assertFalse(this.updated());
    }

    @Test
    void aModelThatCouldNotBeReadWholeIsDeletedByItsId() {
        this.mysql.answer(WARP, List.of(4), FakeMySql.row("id", 4, "name", "spawn", "owner_id", null));

        this.readWarp().delete();

        assertTrue(this.mysql.lines().contains("prepare DELETE FROM warps WHERE id = ?"));
    }

    /** It would be inserted as a new row, or delete none without a word. */
    @Test
    void aModelWhoseIdCouldNotBeReadIsNeitherInsertedNorDeleted() {
        this.mysql.answer(WARP, List.of(4), FakeMySql.row("name", "spawn", "owner_id", null));
        Warp warp = this.readWarp();
        this.mysql.forget();

        assertThrows(IllegalStateException.class, () -> this.database.save(warp));
        assertThrows(IllegalStateException.class, warp::delete);

        assertEquals(List.of(), this.mysql.lines());
    }

    /** The model does not know any more what its row holds: a change would be lost without a word. */
    @Test
    void aChangeAfterARefreshThatFailedIsRefused() {
        this.answerOwner();
        this.answerWarp("spawn", 3, 7);
        Warp warp = this.readWarp();
        this.answerWarp("spawn", 3, 8);
        this.mysql.fail(OWNER, "Communications link failure");
        assertThrows(RuntimeException.class, warp::refresh);
        this.answerOwner();

        assertThrows(IllegalStateException.class, () -> warp.setOwner(new Owner("Lea")));
        assertFalse(this.updated());
    }

    @Test
    void aModelMaySaveItselfAsSoonAsItIsRead() {
        this.answerWarp("spawn", 3, null);
        TracedModel.traceTo(line -> {
            if (line.startsWith("loaded")) this.database.cache().get(Warp.class).iterator().next().setName("lobby");
        });
        try {
            this.readWarp();
        } finally {
            TracedModel.traceTo(line -> { });
        }

        assertTrue(this.updated());
    }

    @Test
    void theSameRowReadByTwoThreadsIsKeptOnce() throws InterruptedException {
        int rows = 5000;
        CyclicBarrier together = new CyclicBarrier(2);
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 2; i++) threads.add(Thread.ofPlatform().start(() -> this.cacheEach(rows, together)));
        for (Thread thread : threads) thread.join();

        assertEquals(rows, this.database.cache().get(Numbered.class).size());
    }

    private void cacheEach(int rows, CyclicBarrier together) {
        for (int number = 1; number <= rows; number++) {
            Numbered model = new Numbered(number);
            model.attachTo(this.database);
            try {
                together.await();
            } catch (InterruptedException | BrokenBarrierException exception) {
                throw new IllegalStateException(exception);
            }
            model.cache();
        }
    }

    private Warp readWarp() {
        return this.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", 4))).getOne();
    }

    private boolean updated() {
        return this.mysql.lines().stream().anyMatch(line -> line.startsWith("prepare UPDATE warps"));
    }

    private void answerWarp(String name, Integer visits, Integer owner) {
        Map<String, Object> row = FakeMySql.row("id", 4, "name", name, "host", "build-1", "visits", visits, "is_public", true, "opened", MADE,
                "owner_id", owner, "created_at", MADE, "updated_at", MADE);
        this.mysql.answer(WARP, List.of(4), row);
    }

    private void answerOwner() {
        this.mysql.answer(OWNER, List.of(7), FakeMySql.row("id", 7, "name", "Ada", "created_at", MADE, "updated_at", null));
    }
}
