package fr.lacaleche.core.databases.mysql.morph.builder.builders;

import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.KeyValue;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class DeleteQueryBuilder<T> extends SqlQueryBuilder<T> {

    private final List<Where> conditions;

    public DeleteQueryBuilder(Query<T> query) {
        super(query);

        this.conditions = new ArrayList<>();
    }

    // Delete

    public DeleteQueryBuilder<T> delete(String table) {
        this.setTable(table);
        return this;
    }

    // Conditions

    public DeleteQueryBuilder<T> where(String key, String value) {
        return this.where(new Where(key, value));
    }

    public DeleteQueryBuilder<T> where(Where... where) {
        this.conditions.addAll(Arrays.stream(where).toList());
        return this;
    }

    @Override
    public String build() {
        final StringBuilder builder = new StringBuilder("DELETE FROM ");

        if (this.getTable() == null || this.getTable().isBlank()) {
            throw new IllegalArgumentException("Table and Where are required");
        }

        builder.append(this.getTable());

        if (conditions != null && !conditions.isEmpty()) {
            builder.append(" WHERE ").append(conditions.stream().map(KeyValue::toQuery).collect(Collectors.joining(" AND ")));
        }

        return builder.toString();
    }

    @Override
    public PreparedStatement prepare() throws SQLException, IllegalArgumentException {
        final PreparedStatement statement = super.prepare();

        if (conditions != null && !conditions.isEmpty()) {
            for (int i = 0; i < conditions.size(); i++) {
                this.setValue(i + 1, conditions.get(i).getValue());
            }
        }

        return statement;
    }

    @Override
    public ResultSet execute() throws SQLException, IllegalArgumentException {
        if (this.getStatement() == null) {
            this.prepare();
        }

        super.execute();
        this.getStatement().executeUpdate();
        return null;
    }
}
