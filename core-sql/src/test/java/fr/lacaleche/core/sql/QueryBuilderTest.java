package fr.lacaleche.core.sql;

import fr.lacaleche.core.sql.fixture.FakeMySql;
import fr.lacaleche.core.sql.fixture.Warp;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.SimpleQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.UpdateQueryBuilder;
import fr.lacaleche.core.sql.morph.query.SimpleQuery;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueryBuilderTest {

    private final FakeMySql mysql = new FakeMySql();
    private final Database database = FakeDatabase.open(this.mysql);
    private final SimpleQuery<Object> query = new SimpleQuery<>(this.database.datastore());

    @AfterEach
    void close() {
        this.database.close();
    }

    @Test
    void sendsATextOfSeveralLinesAsItIsWritten() throws SQLException {
        String text = """
                CREATE TABLE warps (
                    id INT AUTO_INCREMENT PRIMARY KEY
                )""";

        try (SimpleQueryBuilder<Object> builder = new SimpleQueryBuilder<>(this.query, text)) {
            assertNull(builder.execute());
        }

        assertEquals(List.of("prepare " + text, "    execute"), this.mysql.lines());
        assertEquals(0, this.mysql.openStatements());
    }

    @Test
    void givesTheRowsOfAQueryWrittenByHand() throws SQLException {
        this.mysql.answer("SELECT * FROM migrations", null, FakeMySql.row("name", "CreateLogsTable"));

        try (SimpleQueryBuilder<Object> builder = new SimpleQueryBuilder<>(this.query, "SELECT * FROM migrations")) {
            ResultSet rows = builder.execute();

            assertTrue(rows.next());
            assertEquals("CreateLogsTable", rows.getString("name"));
        }
    }

    @Test
    void theStatementIsClosedWhenItsRowsRefuseTo() {
        this.mysql.rowsRefuseToClose();

        this.database.filter(Warp.class).getAll();

        assertEquals(0, this.mysql.openStatements());
    }

    @Test
    void saysWhatAQueryLacks() {
        assertEquals("SelectQueryBuilder has no table: name it with from, into, update or delete",
                assertThrows(IllegalArgumentException.class, () -> new SelectQueryBuilder<>(this.query).select("*").execute()).getMessage());
        assertEquals("A SELECT of warps names no column",
                assertThrows(IllegalArgumentException.class, () -> new SelectQueryBuilder<>(this.query).from("warps").execute()).getMessage());
        assertEquals("An INSERT into warps has no value: every column is null",
                assertThrows(IllegalArgumentException.class, () -> new InsertQueryBuilder<>(this.query).into("warps").insert("name", null).execute()).getMessage());
        assertEquals("An UPDATE of warps changes no column",
                assertThrows(IllegalArgumentException.class, () -> new UpdateQueryBuilder<>(this.query).update("warps").execute()).getMessage());
    }
}
