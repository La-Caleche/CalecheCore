package fr.lacaleche.core.databases.mysql.morph.builder.builders;

import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.KeyValue;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Update;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.WhereIn;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class DeleteQueryBuilder<T> extends SqlQueryBuilder<T> {

    private final List<Where> conditions;
    private final List<WhereIn> whereIn;

    public DeleteQueryBuilder(Query<T> query) {
        super(query);

        this.conditions = new ArrayList<>();
        this.whereIn = new ArrayList<>();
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

    // In

    public DeleteQueryBuilder<T> whereIn(String key, List<String> values) {
        return this.whereIn(new WhereIn(key, values));
    }

    public DeleteQueryBuilder<T> whereIn(WhereIn whereIn) {
        this.whereIn.add(whereIn);
        return this;
    }

    @Override
    public String build() {
        StringBuilder builder = new StringBuilder("DELETE FROM ");

        if (this.getTable() == null || this.getTable().isBlank()) {
            throw new IllegalArgumentException("Table and Where are required");
        }

        builder.append(this.getTable());

        if (conditions != null && whereIn != null && (conditions.size() > 0 || whereIn.size() > 0)) {
            Stream<KeyValue> fullConditions = Stream.concat(conditions.stream(), whereIn.stream());
            builder.append(" WHERE ").append(fullConditions.map(KeyValue::toQuery).collect(Collectors.joining(" AND ")));
        }

        return builder.toString();
    }

    @Override
    public PreparedStatement prepare() throws SQLException, IllegalArgumentException {
        PreparedStatement statement = super.prepare();

        if (conditions != null && conditions.size() > 0) {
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
