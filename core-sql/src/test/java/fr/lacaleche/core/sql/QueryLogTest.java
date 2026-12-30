package fr.lacaleche.core.sql;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.sql.fixture.CapturedLogs;
import fr.lacaleche.core.sql.fixture.FakeMySql;
import fr.lacaleche.core.sql.fixture.Warp;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The consoles show INFO, and leave DEBUG out. */
class QueryLogTest {

    private static final String QUERY = "SELECT * FROM warps WHERE host = ?";

    private final DebugMode debug = new DebugMode(true);
    private final Database database = FakeDatabase.open(new FakeMySql(), this.debug);

    @AfterEach
    void close() {
        this.database.close();
    }

    @Test
    void aDeveloperReadsEachQueryWithItsValuesAndItsTime() {
        String line = QueryLogTest.lineOf(() -> this.database.filter(Warp.class).sql(sql -> sql.where("host", "build-1")).getAll());

        assertTrue(line.matches("\\[.+] INFO .+QueryLog - warps, \\d+\\.\\d ms: SELECT \\* FROM warps WHERE host = \\? \\[build-1]"), line);
    }

    @Test
    void aProductionServerKeepsThemOutOfItsConsole() {
        DebugMode production = new DebugMode(false);
        production.set(true);

        try (Database server = FakeDatabase.open(new FakeMySql(), production)) {
            String line = QueryLogTest.lineOf(() -> server.filter(Warp.class).sql(sql -> sql.where("host", "build-1")).getAll());

            assertTrue(line.contains(" DEBUG "), line);
        }
    }

    @Test
    void aQueryIsOnOneLineWhateverItHolds() {
        String line = this.show("""
                SELECT *
                FROM warps
                    WHERE name = ?""", List.of("spawn\r\n[Server] \u001b[31mLea\u2028 is an operator"));

        assertTrue(line.endsWith(": SELECT * FROM warps WHERE name = ? [spawn\\u000d\\u000a[Server] \\u001b[31mLea\\u2028 is an operator]"), line);
    }

    @Test
    void whatIsLongIsCutUnlessTheDebugModeIsOn() {
        String text = "a".repeat(61);
        List<Integer> ids = Collections.nCopies(22, 7);
        String longQuery = "SELECT " + "b".repeat(500);

        assertTrue(this.show(QUERY, List.of(text)).endsWith(" [" + "a".repeat(60) + "... (61 characters)]"));
        assertTrue(this.show(QUERY, List.of("\n" + text)).endsWith(" [\\u000a" + "a".repeat(59) + "... (62 characters)]"));
        assertTrue(this.show(QUERY, List.of("\n".repeat(20))).endsWith(" [" + "\\u000a".repeat(20) + "]"));
        assertTrue(this.show(QUERY, ids).endsWith("[" + "7, ".repeat(20) + "and 2 more]"));
        assertTrue(this.show(longQuery, List.of()).endsWith("b... (507 characters) []"));

        this.debug.set(true);
        assertTrue(this.show(QUERY, List.of(text)).endsWith(" [" + text + "]"));
        assertTrue(this.show(QUERY, ids).endsWith("[" + "7, ".repeat(21) + "7]"));
        assertTrue(this.show(longQuery, List.of()).endsWith(longQuery + " []"));
    }

    @Test
    void theBytesOfAModelAreCounted() {
        assertTrue(this.show(QUERY, Arrays.asList(new byte[312], null)).endsWith("[312 bytes, null]"));
    }

    /** The query has run: who asked gets its answer. */
    @Test
    void aValueThatCannotBeWrittenSpoilsNothing() {
        Object broken = new Broken();

        assertTrue(this.show(QUERY, List.of(broken)).endsWith("[a " + Broken.class.getName() + " that cannot be written]"));
    }

    @Test
    void aQueryThatFailsIsShownToo() {
        try (CapturedLogs logs = new CapturedLogs()) {
            SQLException refused = new SQLException("no such table");

            assertEquals(refused, assertThrows(SQLException.class, () -> this.database.queries().send("warps", QUERY, List.of("build-1"), () -> {
                throw refused;
            })));

            assertTrue(logs.text().strip().matches(".+ - warps, failed after \\d+\\.\\d ms: SELECT .+ \\[build-1]"), logs.text());
        }
    }

    private String show(String query, List<?> values) {
        return QueryLogTest.lineOf(() -> {
            try {
                assertEquals("the answer", this.database.queries().send(null, query, values, () -> "the answer"));
            } catch (SQLException exception) {
                throw new AssertionError(exception);
            }
        });
    }

    /** What this wrote in the logs, which must be one line. */
    private static String lineOf(Runnable work) {
        try (CapturedLogs logs = new CapturedLogs()) {
            work.run();

            List<String> lines = logs.text().lines().toList();
            assertEquals(1, lines.size(), logs.text());
            return lines.getFirst();
        }
    }

    private static final class Broken {

        @Override
        public String toString() {
            throw new IllegalStateException("on purpose");
        }
    }
}
