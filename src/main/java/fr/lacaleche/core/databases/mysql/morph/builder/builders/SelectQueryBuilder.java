package fr.lacaleche.core.databases.mysql.morph.builder.builders;

import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.*;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.utils.CalecheDebug;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SelectQueryBuilder<T> extends SqlQueryBuilder<T> {

    private final List<Selector> selectors;
    private final List<Where> conditions;
    private final List<WhereIn> whereIn;
    private final List<Order> orders;
    private final List<Selector> groups;
    private Limit limit;

    public SelectQueryBuilder(Query<T> query) {
        super(query);

        this.selectors = new ArrayList<>();
        this.conditions = new ArrayList<>();
        this.whereIn = new ArrayList<>();
        this.orders = new ArrayList<>();
        this.groups = new ArrayList<>();
    }

    // Selectors

    public SelectQueryBuilder<T> select(String selector) {
        return this.select(new Selector(selector));
    }

    public SelectQueryBuilder<T> select(Selector... selector) {
        this.selectors.addAll(Arrays.stream(selector).toList());
        return this;
    }

    // From

    public SelectQueryBuilder<T> from(String table) {
        this.setTable(table);
        return this;
    }

    // Order

    public SelectQueryBuilder<T> orderBy(String order, Order.Direction direction) {
        return this.orderBy(new Order(order, direction));
    }

    public SelectQueryBuilder<T> orderBy(String... orders) {
        return this.orderBy((Order) Arrays.stream(orders).map(s -> new Order(s, Order.Direction.ASC)).toList());
    }

    public SelectQueryBuilder<T> orderBy(Order... order) {
        this.orders.addAll(Arrays.stream(order).toList());
        return this;
    }

    // Group by

    public SelectQueryBuilder<T> groupBy(String... groups) {
        return this.groupBy((Selector) Arrays.stream(groups).map(Selector::new).toList());
    }

    public SelectQueryBuilder<T> groupBy(Selector... selector) {
        this.groups.addAll(Arrays.stream(selector).toList());
        return this;
    }

    // Where

    public SelectQueryBuilder<T> where(String key, String value) {
        return this.where(new Where(key, value));
    }

    public SelectQueryBuilder<T> where(Where... where) {
        this.conditions.addAll(Arrays.stream(where).toList());
        return this;
    }

    // In

    public SelectQueryBuilder<T> whereIn(String key, List<String> values) {
        return this.whereIn(new WhereIn(key, values));
    }

    public SelectQueryBuilder<T> whereIn(WhereIn whereIn) {
        this.whereIn.add(whereIn);
        return this;
    }

    // Limit

    public SelectQueryBuilder<T> limit(int limit) {
        this.limit = new Limit(limit);
        return this;
    }

    @Override
    public String build() {
        StringBuilder builder = new StringBuilder("SELECT ");

        if (selectors.size() < 1 || this.getTable() == null || this.getTable().isBlank()) {
            throw new IllegalArgumentException("Selector, Table, and Where are required");
        }

        builder.append(selectors.stream().map(Selector::toQuery).collect(Collectors.joining(", ")));
        builder.append(" FROM ").append(this.getTable());

        if (conditions != null && whereIn != null && (conditions.size() > 0 || whereIn.size() > 0)) {
            Stream<KeyValue> fullConditions = Stream.concat(conditions.stream(), whereIn.stream());
            builder.append(" WHERE ").append(fullConditions.map(KeyValue::toQuery).collect(Collectors.joining(" AND ")));
        }

        if (groups != null && groups.size() > 0) {
            builder.append(" GROUP BY ").append(groups.stream().map(Selector::toQuery).collect(Collectors.joining(", ")));
        }

        if (orders != null && orders.size() > 0) {
            builder.append(" ORDER BY ").append(orders.stream().map(Order::toQuery).collect(Collectors.joining(", ")));
        }

        if (limit != null) {
            builder.append(" LIMIT ").append(limit.toQuery());
        }

        return builder.toString();
    }

    @Override
    public PreparedStatement prepare() throws SQLException, IllegalArgumentException {
        PreparedStatement statement = super.prepare();

        if (conditions != null && whereIn != null && (conditions.size() > 0 || whereIn.size() > 0)) {
            List<KeyValue> fullConditions = Stream.concat(conditions.stream(), whereIn.stream()).toList();
            int index = 1;

            for (KeyValue keyValue : fullConditions) {
                if (keyValue instanceof WhereIn whereIn && whereIn.getValue() instanceof List list) {
                    int from = index;
                    for (Object o : list) {
                        this.setValue(index++, o.toString(), false);
                    }
                    this.debugList(from, index - 1, list);
                    continue;
                }

                this.setValue(index++, keyValue.getValue());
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
        this.setResultSet(this.getStatement().executeQuery());
        return this.getResultSet();
    }
}
