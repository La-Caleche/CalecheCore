package fr.lacaleche.core.sql.morph.builder;

import fr.lacaleche.core.sql.morph.query.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SelectQueryBuilder<T> extends QueryBuilder<T> {

    private final List<Selector> selectors = new ArrayList<>();
    private final List<Where> conditions = new ArrayList<>();
    private final List<Selector> groups = new ArrayList<>();
    private final List<Order> orders = new ArrayList<>();
    private Integer limit;

    public SelectQueryBuilder(Query<T> query) {
        super(query);
    }

    public SelectQueryBuilder<T> select(String selector) {
        return this.select(new Selector(selector));
    }

    public SelectQueryBuilder<T> select(Selector... selectors) {
        this.selectors.addAll(List.of(selectors));
        return this;
    }

    public SelectQueryBuilder<T> from(String table) {
        this.setTable(table);
        return this;
    }

    public SelectQueryBuilder<T> where(String key, String value) {
        return this.where(new Where(key, value));
    }

    /** Every condition must hold. */
    public SelectQueryBuilder<T> where(Where... conditions) {
        this.conditions.addAll(List.of(conditions));
        return this;
    }

    public SelectQueryBuilder<T> groupBy(Selector... groups) {
        this.groups.addAll(List.of(groups));
        return this;
    }

    public SelectQueryBuilder<T> orderBy(String column, Order.Direction direction) {
        return this.orderBy(new Order(column, direction));
    }

    public SelectQueryBuilder<T> orderBy(Order... orders) {
        this.orders.addAll(List.of(orders));
        return this;
    }

    public SelectQueryBuilder<T> limit(int limit) {
        this.limit = limit;
        return this;
    }

    @Override
    protected String build() {
        if (this.selectors.isEmpty()) throw new IllegalArgumentException("A SELECT of %s names no column".formatted(this.getTable()));

        StringBuilder text = new StringBuilder("SELECT ")
                .append(this.selectors.stream().map(Selector::toQuery).collect(Collectors.joining(", ")))
                .append(" FROM ").append(this.getTable());
        if (!this.conditions.isEmpty())
            text.append(" WHERE ").append(this.conditions.stream().map(Where::toQuery).collect(Collectors.joining(" AND ")));
        if (!this.groups.isEmpty())
            text.append(" GROUP BY ").append(this.groups.stream().map(Selector::toQuery).collect(Collectors.joining(", ")));
        if (!this.orders.isEmpty())
            text.append(" ORDER BY ").append(this.orders.stream().map(Order::toQuery).collect(Collectors.joining(", ")));
        if (this.limit != null) text.append(" LIMIT ").append(this.limit);
        return text.toString();
    }

    @Override
    protected void setValues() throws SQLException {
        int index = 1;
        for (Where condition : this.conditions) {
            Object value = condition.getValue();
            if (value == null) continue;

            if (condition instanceof Where.In || condition instanceof Where.NotIn) {
                for (Object one : (List<?>) value) this.setValue(index++, one.toString());
            } else {
                this.setValue(index++, value);
            }
        }
    }

    @Override
    protected ResultSet run(PreparedStatement statement) throws SQLException {
        return statement.executeQuery();
    }
}
