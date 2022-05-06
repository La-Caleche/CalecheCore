package fr.lacaleche.core.databases.mysql.morph.builder.interfaces;

import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public interface QueryBuilder<T> {

    StringBuilder getDebugBuilder();

    Query<T> getQuery();

    PreparedStatement getStatement();

    String build();

    String reduceQuery(String query);

    PreparedStatement prepare() throws SQLException, IllegalArgumentException;

    void setValue(int id, Object value) throws SQLException;

    void setValue(int id, Object value, boolean debug) throws SQLException;

    void debugList(int from, int to, Object value);

    ResultSet execute() throws SQLException;

    ResultSet getResultSet();

    void setResultSet(ResultSet set);

    void close();

    void setTable(String table);

    String getTable();

}
