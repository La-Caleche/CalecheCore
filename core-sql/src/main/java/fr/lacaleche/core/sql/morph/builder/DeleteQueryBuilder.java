package fr.lacaleche.core.sql.morph.builder;

import fr.lacaleche.core.sql.morph.query.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DeleteQueryBuilder<T> extends QueryBuilder<T> {

    private final List<Where> conditions = new ArrayList<>();

    public DeleteQueryBuilder(Query<T> query) {
        super(query);
    }

    public DeleteQueryBuilder<T> delete(String table) {
        this.setTable(table);
        return this;
    }

    /** Every condition must hold. Without one, every row goes. */
    public DeleteQueryBuilder<T> where(Where... conditions) {
        this.conditions.addAll(List.of(conditions));
        return this;
    }

    @Override
    protected String build() {
        String text = "DELETE FROM " + this.getTable();
        if (this.conditions.isEmpty()) return text;
        return text + " WHERE " + this.conditions.stream().map(Where::toQuery).collect(Collectors.joining(" AND "));
    }

    @Override
    protected void setValues() throws SQLException {
        int index = 1;
        for (Where condition : this.conditions) this.setValue(index++, condition.getValue());
    }

    @Override
    protected ResultSet run(PreparedStatement statement) throws SQLException {
        statement.executeUpdate();
        return null;
    }
}
