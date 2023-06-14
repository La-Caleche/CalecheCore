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

public class InsertQueryBuilder<T> extends SqlQueryBuilder<T> {

    private List<Insert> inserts;

    public InsertQueryBuilder(Query<T> query) {
        super(query);

        this.inserts = new ArrayList<>();
    }

    // Insert

    public InsertQueryBuilder<T> insert(String key, Object value) {
        return this.insert(new Insert(key, value));
    }

    public InsertQueryBuilder<T> insert(Insert... insert) {
        this.inserts.addAll(Arrays.stream(insert).filter(i -> i.getValue() != null).toList());
        return this;
    }

    // Into

    public InsertQueryBuilder<T> into(String table) {
        this.setTable(table);
        return this;
    }

    @Override
    public String build() {
        StringBuilder builder = new StringBuilder("INSERT INTO ");

        if (this.getTable() == null || this.getTable().isBlank() || inserts == null || inserts.size() < 1) {
            throw new IllegalArgumentException("Table and Inserts are required");
        }

        builder.append(this.getTable()).append(" (").append(inserts.stream().map(Insert::toQuery).collect(Collectors.joining(", "))).append(") ");
        builder.append("VALUES (");
        for (int i = 0; i < inserts.size(); i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append("?");
        }
        builder.append(")");

        return builder.toString();
    }

    @Override
    public PreparedStatement prepare() throws SQLException, IllegalArgumentException {
        PreparedStatement statement = super.prepare();

        if (inserts != null && inserts.size() > 0) {
            for (int i = 0; i < inserts.size(); i++) {
                if (inserts.get(i).getValue() == null) continue;

                this.setValue(i + 1, inserts.get(i).getValue());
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
        this.setResultSet(this.getStatement().getGeneratedKeys());
        return this.getResultSet();
    }
}
