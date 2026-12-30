package fr.lacaleche.core.sql.morph.builder;

import fr.lacaleche.core.sql.morph.query.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** A column without a value is left out of the query: MySQL gives it its default. */
public class InsertQueryBuilder<T> extends QueryBuilder<T> {

    private final List<Insert> inserts = new ArrayList<>();

    public InsertQueryBuilder(Query<T> query) {
        super(query);
    }

    public InsertQueryBuilder<T> into(String table) {
        this.setTable(table);
        return this;
    }

    public InsertQueryBuilder<T> insert(String key, Object value) {
        return this.insert(new Insert(key, value));
    }

    public InsertQueryBuilder<T> insert(Insert... inserts) {
        for (Insert insert : inserts)
            if (insert.getValue() != null) this.inserts.add(insert);
        return this;
    }

    @Override
    protected String build() {
        if (this.inserts.isEmpty()) throw new IllegalArgumentException("An INSERT into %s has no value: every column is null".formatted(this.getTable()));

        return "INSERT INTO %s (%s) VALUES (%s)".formatted(this.getTable(),
                this.inserts.stream().map(Insert::toQuery).collect(Collectors.joining(", ")),
                this.inserts.stream().map(insert -> "?").collect(Collectors.joining(", ")));
    }

    @Override
    protected void setValues() throws SQLException {
        int index = 1;
        for (Insert insert : this.inserts) this.setValue(index++, insert.getValue());
    }

    @Override
    protected ResultSet run(PreparedStatement statement) throws SQLException {
        statement.executeUpdate();
        return statement.getGeneratedKeys();
    }
}
