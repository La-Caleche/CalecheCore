package fr.lacaleche.core.databases.mysql.morph.builder;

import fr.lacaleche.core.databases.mysql.morph.builder.sql.*;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class SqlQueryBuilder<T> {

    private Query<T> query;

    private QueryType queryType;
    private Map<String, Object> options;


    public SqlQueryBuilder(Query<T> query) {
        this.query = query;
        this.options = new HashMap<>();
    }

    public SqlQueryBuilder<T> select(String selector) {
        return this.select(new Selector(selector));
    }

    public SqlQueryBuilder<T> select(Selector... selector) {
        this.queryType = QueryType.SELECT;
        this.newSelector(selector);
        return this;
    }

    public SqlQueryBuilder<T> into(String table) {
        this.table(table);
        return this;
    }

    public SqlQueryBuilder<T> from(String table) {
        this.table(table);
        return this;
    }

    public SqlQueryBuilder<T> order(Order... order) {
        List<Order> orders = (List<Order>) this.options.getOrDefault("orders", new ArrayList<Order>());
        orders.addAll(Arrays.stream(order).toList());
        this.options.put("orders", orders);

        return this;
    }

    public SqlQueryBuilder<T> groupBy(Selector... selector) {
        List<Selector> groups = (List<Selector>) this.options.getOrDefault("groups", new ArrayList<Selector>());
        groups.addAll(Arrays.stream(selector).toList());
        this.options.put("groups", groups);

        return this;
    }

    public SqlQueryBuilder<T> where(Where... where) {
        List<Where> conditions = (List<Where>) this.options.getOrDefault("conditions", new ArrayList<Where>());
        conditions.addAll(Arrays.stream(where).toList());
        this.options.put("conditions", conditions);

        return this;
    }

    public SqlQueryBuilder<T> update(Update... update) {
        this.queryType = QueryType.UPDATE;

        List<Update> updates = (List<Update>) this.options.getOrDefault("updates", new ArrayList<Update>());
        updates.addAll(Arrays.stream(update).toList());
        this.options.put("updates", updates);

        return this;
    }

    public SqlQueryBuilder<T> delete(String selector) {
        return this.delete(new Selector(selector));
    }

    public SqlQueryBuilder<T> delete(Selector... selector) {
        this.queryType = QueryType.DELETE;
        this.newSelector(selector);
        return this;
    }

    public SqlQueryBuilder<T> insert(Insert... insert) {
        this.queryType = QueryType.INSERT;

        List<Insert> inserts = (List<Insert>) this.options.getOrDefault("inserts", new ArrayList<Insert>());
        inserts.addAll(Arrays.stream(insert).toList());
        this.options.put("inserts", inserts);

        return this;
    }

    public PreparedStatement build() throws SQLException, IllegalArgumentException {
        if (queryType == QueryType.SELECT) {
            return buildSelect();
        } else if (queryType == QueryType.UPDATE) {
            return buildUpdate();
        } else if (queryType == QueryType.DELETE) {
            return buildDelete();
        } else if (queryType == QueryType.INSERT) {
            return buildInsert();
        }
        return null;
    }

    private void newSelector(Selector... selector) {
        List<Selector> selectors = (List<Selector>) this.options.getOrDefault("selectors", new ArrayList<Selector>());
        selectors.addAll(Arrays.stream(selector).toList());
        this.options.put("selectors", selectors);
    }

    private void table(String table) {
        this.options.put("table", table);
    }

    private PreparedStatement buildSelect() throws SQLException, IllegalArgumentException {
        StringBuilder builder = new StringBuilder("SELECT ");
        List<Selector> selectors = (List<Selector>) this.options.get("selectors");
        String table = this.options.get("table").toString();
        List<Where> wheres = (List<Where>) this.options.get("conditions");
        List<Order> orders = (List<Order>) this.options.get("orders");
        List<Selector> groups = (List<Selector>) this.options.get("groups");

        if (selectors.size() < 1 || table == null || table.isBlank()) {
            throw new IllegalArgumentException("Selector, Table, and Where are required");
        }

        builder.append(selectors.stream().map(Selector::toQuery).collect(Collectors.joining(", ")));
        builder.append(" FROM ").append(table);

        if (wheres.size() > 0) {
            builder.append(wheres.stream().map(Where::toQuery).collect(Collectors.joining(" AND ")));
        }

        if (groups.size() > 0) {
            builder.append(" GROUP BY ").append(groups.stream().map(Selector::toQuery).collect(Collectors.joining(", ")));
        }

        if (orders.size() > 0) {
            builder.append(" ORDER BY ").append(orders.stream().map(Order::toQuery).collect(Collectors.joining(", ")));
        }

        PreparedStatement statement = this.query.getConnection().prepareStatement(builder.toString());
        for (int i = 0; i < wheres.size(); i++) {
            statement.setObject(i + 1, wheres.get(i).getValue());
        }

        return statement;
    }

    private PreparedStatement buildUpdate() throws SQLException, IllegalArgumentException {
        StringBuilder builder = new StringBuilder("UPDATE ");
        List<Update> updates = (List<Update>) this.options.get("updates");
        String table = this.options.get("table").toString();
        List<Where> wheres = (List<Where>) this.options.get("conditions");

        if (updates.size() < 1 || table == null || table.isBlank()) {
            throw new IllegalArgumentException("Update, Table, and Where are required");
        }

        builder.append(table).append(" SET ").append(updates.stream().map(Update::toQuery).collect(Collectors.joining(", ")));

        if (wheres.size() > 0) {
            builder.append(" WHERE ").append(wheres.stream().map(Where::toQuery).collect(Collectors.joining(" AND ")));
        }

        PreparedStatement statement = this.query.getConnection().prepareStatement(builder.toString());
        for (int i = 0; i < updates.size(); i++) {
            statement.setObject(i + 1, updates.get(i).getValue());
        }
        for (int i = 0; i < wheres.size(); i++) {
            statement.setObject(i + updates.size() + 1, wheres.get(i).getValue());
        }

        return statement;
    }

    private PreparedStatement buildDelete() throws SQLException, IllegalArgumentException {
        StringBuilder builder = new StringBuilder("DELETE FROM ");
        String table = this.options.get("table").toString();
        List<Where> wheres = (List<Where>) this.options.get("conditions");

        if (table == null || table.isBlank()) {
            throw new IllegalArgumentException("Table and Where are required");
        }

        builder.append(table);

        if (wheres.size() > 0) {
            builder.append(" WHERE ").append(wheres.stream().map(Where::toQuery).collect(Collectors.joining(" AND ")));
        }

        PreparedStatement statement = this.query.getConnection().prepareStatement(builder.toString());
        for (int i = 0; i < wheres.size(); i++) {
            statement.setObject(i + 1, wheres.get(i).getValue());
        }

        return statement;
    }

    private PreparedStatement buildInsert() throws SQLException, IllegalArgumentException {
        StringBuilder builder = new StringBuilder("INSERT INTO ");
        String table = this.options.get("table").toString();
        List<Insert> inserts = (List<Insert>) this.options.get("inserts");

        if (table == null || table.isBlank()) {
            throw new IllegalArgumentException("Table and Inserts are required");
        }

        builder.append(table).append(" (").append(inserts.stream().map(Insert::toQuery).collect(Collectors.joining(", "))).append(") ");
        builder.append("VALUES (");
        for (int i = 0; i < inserts.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append("?");
        }
        builder.append(")");

        PreparedStatement statement = this.query.getConnection().prepareStatement(builder.toString());
        for (int i = 0; i < inserts.size(); i++) {
            statement.setObject(i + 1, inserts.get(i).getValue());
        }

        return statement;
    }

    private enum QueryType {
        SELECT, UPDATE, DELETE, INSERT
    }
}
