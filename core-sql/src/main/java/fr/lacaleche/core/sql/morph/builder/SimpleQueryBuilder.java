package fr.lacaleche.core.sql.morph.builder;

import fr.lacaleche.core.sql.morph.query.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** A query written by hand, sent as it is. Never put in it what a player typed: the other builders take values apart. */
public class SimpleQueryBuilder<T> extends QueryBuilder<T> {

    private final String text;

    public SimpleQueryBuilder(Query<T> query, String text) {
        super(query);
        this.text = text;
    }

    @Override
    protected String build() {
        return this.text;
    }

    @Override
    protected void setValues() {
        // The text holds its values.
    }

    @Override
    protected ResultSet run(PreparedStatement statement) throws SQLException {
        return statement.execute() ? statement.getResultSet() : null;
    }
}
