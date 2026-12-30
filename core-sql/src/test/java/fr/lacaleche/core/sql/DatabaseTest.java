package fr.lacaleche.core.sql;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.Subscription;
import fr.lacaleche.core.sql.fixture.CapturedLogs;
import fr.lacaleche.core.sql.fixture.FakeMySql;
import fr.lacaleche.core.sql.fixture.TracedModel;
import fr.lacaleche.core.sql.fixture.Warp;
import fr.lacaleche.core.sql.model.Log;
import fr.lacaleche.core.sql.model.ModelChange;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.parser.AbstractParser;
import fr.lacaleche.core.sql.morph.query.Query;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseTest {

    private static final DebugMode PRODUCTION = new DebugMode(false);

    private final FakeMySql mysql = new FakeMySql();
    private final Database database = FakeDatabase.open(this.mysql);
    private final List<String> told = new ArrayList<>();

    @AfterEach
    void close() {
        TracedModel.traceTo(line -> { });
        this.database.close();
    }

    static Stream<Consumer<SqlModel>> whatNeedsADatabase() {
        return Stream.of(SqlModel::save, SqlModel::insert, SqlModel::insertOrSave, SqlModel::delete, SqlModel::refresh, SqlModel::cache,
                SqlModel::expireNow, model -> model.expireIn(1), SqlModel::cancelExpiration);
    }

    @ParameterizedTest
    @MethodSource("whatNeedsADatabase")
    void aModelMadeByHandSaysToInsertIt(Consumer<SqlModel> action) {
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> action.accept(new Warp("spawn", "build-1")));

        assertEquals("This Warp belongs to no database yet: call database.insert(model) first", exception.getMessage());
    }

    @Test
    void anInsertedModelSavesAndDeletesItself() {
        Warp warp = this.database.insert(new Warp("spawn", "build-1"));
        this.mysql.forget();

        warp.setName("lobby");
        warp.delete();

        assertTrue(this.mysql.lines().stream().anyMatch(line -> line.startsWith("prepare UPDATE warps")));
        assertTrue(this.mysql.lines().contains("prepare DELETE FROM warps WHERE id = ?"));
    }

    @Test
    void savingAModelWithoutAnIdInsertsIt() {
        Warp warp = new Warp("spawn", "build-1");

        assertSame(warp, this.database.save(warp));

        assertEquals(1, warp.getId());
    }

    @Test
    void tellsWhatIsWrittenOnceItIs() {
        TracedModel.traceTo(line -> this.told.add("the model: " + line));
        this.database.onChange(this::note);

        Warp warp = this.database.insert(new Warp("spawn", "build-1"));
        warp.setName("lobby");
        warp.delete();

        List<String> expected = List.of("INSERTED Warp #1", "SAVED Warp #1", "DELETED Warp #1");
        assertEquals(expected, this.told.stream().filter(line -> line.contains("ED Warp")).toList());
        assertTrue(this.told.indexOf("the model: saved Warp #1") < this.told.indexOf("SAVED Warp #1"));
        assertTrue(this.told.indexOf("the model: deleted Warp #1") < this.told.indexOf("DELETED Warp #1"));
    }

    @Test
    void tellsNothingWhenNothingIsWritten() {
        Warp warp = this.database.insert(new Warp("spawn", "build-1"));
        this.database.onChange(this::note);

        warp.setName("spawn");
        this.mysql.fail("DELETE FROM warps WHERE id = ?", "Lock wait timeout exceeded");
        assertThrows(RuntimeException.class, warp::delete);

        assertEquals(List.of(), this.told);
    }

    @Test
    void tellsTheRowsOfTheLogsToo() {
        List<ModelChange> changes = new ArrayList<>();
        this.database.onChange(changes::add);

        this.database.insert(new Warp("spawn", "build-1"));

        Log log = (Log) changes.getFirst().model();
        assertEquals("Insert Warp", log.getSource());
        assertEquals("{\"id\":1}", log.getData());
    }

    @Test
    void aClosedListenerIsToldNothingMore() {
        Consumer<ModelChange> listener = this::note;
        Subscription first = this.database.onChange(listener);
        Subscription second = this.database.onChange(listener);

        first.close();
        first.close();
        this.database.tell(new ModelChange(ModelChange.Kind.SAVED, new Warp("spawn", "build-1")));
        assertEquals(1, this.told.size());

        second.close();
        this.database.tell(new ModelChange(ModelChange.Kind.SAVED, new Warp("spawn", "build-1")));
        assertEquals(1, this.told.size());
    }

    @Test
    void aListenerClosedByTheOneBeforeItIsNotTold() {
        Subscription[] second = {null};
        this.database.onChange(change -> second[0].close());
        second[0] = this.database.onChange(this::note);

        this.database.tell(new ModelChange(ModelChange.Kind.SAVED, new Warp("spawn", "build-1")));

        assertEquals(List.of(), this.told);
    }

    @Test
    void aListenerThatFailsDoesNotStopTheNextOnes() {
        try (CapturedLogs logs = new CapturedLogs()) {
            this.database.onChange(change -> {
                throw new IllegalStateException("Redis is away");
            });
            this.database.onChange(change -> {
                throw new NoClassDefFoundError("com/example/Library");
            });
            this.database.onChange(this::note);

            this.database.insert(new Warp("spawn", "build-1"));

            assertTrue(this.told.contains("INSERTED Warp #1"));
            assertTrue(logs.text().contains("failed on INSERTED Warp #1"), logs.text());
            assertTrue(logs.text().contains(DatabaseTest.class.getName() + "$$Lambda"), logs.text());
            assertTrue(logs.text().contains("Redis is away"));
        }
    }

    @Test
    void warnsWhenTheMainThreadWaitsForMySql() {
        try (CapturedLogs logs = new CapturedLogs();
             Database onMainThread = new Database(FakeDatabase.SETTINGS, () -> true, PRODUCTION,
                     new SqlConnection("a fake one", PRODUCTION, this.mysql::connect))) {
            onMainThread.open();

            onMainThread.insert(new Warp("spawn", "build-1"));

            assertTrue(logs.text().contains("A Warp is inserted on the main thread"), logs.text());
        }
    }

    @Test
    void parsersRunByPriorityWhateverTheOrderTheyAreAddedIn() {
        this.mysql.answer("SELECT * FROM warps", null, FakeMySql.row("id", 4));
        this.database.addParser(new NotingParser("last"), 7);
        this.database.addParser(new NotingParser("first"), -1);
        this.database.addParser(new NotingParser("between"), 6);

        this.database.filter(Warp.class).getAll();

        assertEquals(List.of("first", "between", "last"), this.told);
    }

    @Test
    void closesTwiceAndForgetsTheModels() {
        Warp warp = this.database.insert(new Warp("spawn", "build-1"));
        assertTrue(this.database.cache().contains(warp));

        this.database.close();
        this.database.close();

        assertFalse(this.database.cache().contains(warp));
        assertFalse(this.database.open());
    }

    @Test
    void givesNothingWhenThereIsNothing() {
        assertNull(this.database.filter(Warp.class).getOne());
        assertThrows(IllegalArgumentException.class, () -> this.database.filter(Warp.class).getOneOrThrow(() -> new IllegalArgumentException("No warp")));
    }

    private void note(ModelChange change) {
        this.told.add(change.toString());
    }

    private final class NotingParser extends AbstractParser {

        private final String name;

        private NotingParser(String name) {
            this.name = name;
        }

        @Override
        public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) {
            DatabaseTest.this.told.add(this.name);
        }
    }
}
