package fr.lacaleche.core.sql.morph.builder;

import fr.lacaleche.core.sql.morph.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Writes a query and sends it. Closing it closes the rows it gave. */
public abstract class QueryBuilder<T> implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(QueryBuilder.class);

    private final Query<T> query;
    private final List<Object> values = new ArrayList<>();
    private String table;
    private String text;
    private PreparedStatement statement;
    private ResultSet rows;

    protected QueryBuilder(Query<T> query) {
        this.query = query;
    }

    public Query<T> getQuery() {
        return this.query;
    }

    /** @return the rows, or the ids MySQL gave to what was inserted; null for a query that gives nothing back */
    public ResultSet execute() throws SQLException {
        if (this.statement == null) this.prepare();

        this.rows = this.query.database().queries().send(this.table, this.text, this.values, () -> this.run(this.statement));
        return this.rows;
    }

    public PreparedStatement prepare() throws SQLException {
        this.text = this.build();
        this.statement = this.query.getConnection().prepareStatement(this.text, Statement.RETURN_GENERATED_KEYS);
        this.setValues();
        return this.statement;
    }

    @Override
    public void close() {
        try (PreparedStatement _ = this.statement; ResultSet _ = this.rows) {
            // The rows first, then the statement, even when the rows refuse.
        } catch (SQLException exception) {
            LOGGER.error("A query did not close well: {}", this.text, exception);
        }
    }

    protected abstract String build();

    /** Gives a value to each question mark of the text, in their order. */
    protected abstract void setValues() throws SQLException;

    protected abstract ResultSet run(PreparedStatement statement) throws SQLException;

    protected void setValue(int index, Object value) throws SQLException {
        this.values.add(value);
        if (value instanceof String string) this.statement.setString(index, string);
        else this.statement.setObject(index, value);
    }

    protected void setTable(String table) {
        this.table = table;
    }

    protected String getTable() {
        if (this.table == null || this.table.isBlank())
            throw new IllegalArgumentException("%s has no table: name it with from, into, update or delete".formatted(this.getClass().getSimpleName()));
        return this.table;
    }
}
