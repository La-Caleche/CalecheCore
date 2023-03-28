package fr.lacaleche.core.databases.mysql.morph.builder.builders;

import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Insert;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Update;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.utils.Logger;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class UpdateQueryBuilder<T> extends SqlQueryBuilder<T> {

    private List<Update> updates;
    private List<Where> conditions;

    public UpdateQueryBuilder(Query<T> query) {
        super(query);

        this.updates = new ArrayList<>();
        this.conditions = new ArrayList<>();
    }

    // Update

    public UpdateQueryBuilder<T> update(String table) {
        this.setTable(table);
        return this;
    }

    // Set

    public UpdateQueryBuilder<T> set(String column, Object value) {
        this.updates.add(new Update(column, value));
        return this;
    }

    public UpdateQueryBuilder<T> set(Update... update) {
        this.updates.addAll(Arrays.stream(update).toList());
        return this;
    }

    // Conditions

    public UpdateQueryBuilder<T> where(String key, String value) {
        return this.where(new Where(key, value));
    }

    public UpdateQueryBuilder<T> where(Where... where) {
        this.conditions.addAll(Arrays.stream(where).toList());
        return this;
    }

    @Override
    public String build() {
        StringBuilder builder = new StringBuilder("UPDATE ");

        if (updates.size() < 1 || this.getTable() == null || this.getTable().isBlank()) {
            Logger.info("Update: " + updates.size());
            Logger.info("Table: " + this.getTable());

            throw new IllegalArgumentException("Update, Table, and Where are required");
        }

        builder.append(this.getTable()).append(" SET ").append(updates.stream().map(Update::toQuery).collect(Collectors.joining(", ")));

        if (conditions != null && conditions.size() > 0) {
            builder.append(" WHERE ").append(conditions.stream().map(Where::toQuery).collect(Collectors.joining(" AND ")));
        }

        return builder.toString();
    }

    @Override
    public PreparedStatement prepare() throws SQLException, IllegalArgumentException {
        PreparedStatement statement = super.prepare();

        if (updates != null && updates.size() > 0) {
            for (int i = 0; i < updates.size(); i++) {
                this.setValue(i + 1, updates.get(i).getValue());
            }
        }

        if (conditions != null && conditions.size() > 0) {
            int incUpdates = updates != null ? updates.size() : 0;
            for (int i = 0; i < conditions.size(); i++) {
                this.setValue(i + incUpdates + 1, conditions.get(i).getValue());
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
