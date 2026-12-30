package fr.lacaleche.core.sql.morph.builder;

import fr.lacaleche.core.sql.morph.query.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class UpdateQueryBuilder<T> extends QueryBuilder<T> {

    private final List<Update> updates = new ArrayList<>();
    private final List<Where> conditions = new ArrayList<>();

    public UpdateQueryBuilder(Query<T> query) {
        super(query);
    }

    public UpdateQueryBuilder<T> update(String table) {
        this.setTable(table);
        return this;
    }

    public UpdateQueryBuilder<T> set(Update... updates) {
        this.updates.addAll(List.of(updates));
        return this;
    }

    /** Every condition must hold. */
    public UpdateQueryBuilder<T> where(Where... conditions) {
        this.conditions.addAll(List.of(conditions));
        return this;
    }

    @Override
    protected String build() {
        if (this.updates.isEmpty()) throw new IllegalArgumentException("An UPDATE of %s changes no column".formatted(this.getTable()));

        String text = "UPDATE " + this.getTable() + " SET " + this.updates.stream().map(Update::toQuery).collect(Collectors.joining(", "));
        if (this.conditions.isEmpty()) return text;
        return text + " WHERE " + this.conditions.stream().map(Where::toQuery).collect(Collectors.joining(" AND "));
    }

    @Override
    protected void setValues() throws SQLException {
        int index = 1;
        for (Update update : this.updates) this.setValue(index++, update.getValue());
        for (Where condition : this.conditions) this.setValue(index++, condition.getValue());
    }

    @Override
    protected ResultSet run(PreparedStatement statement) throws SQLException {
        statement.executeUpdate();
        return null;
    }
}
