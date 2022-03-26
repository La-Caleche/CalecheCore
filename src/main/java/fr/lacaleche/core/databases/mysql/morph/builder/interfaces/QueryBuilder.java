package fr.lacaleche.core.databases.mysql.morph.builder.interfaces;

import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public interface QueryBuilder<T> {

    public StringBuilder getDebugBuilder();

    public Query<T> getQuery();

    public PreparedStatement getStatement();

    public String build();

    public PreparedStatement prepare() throws SQLException, IllegalArgumentException;

    public void setValue(int id, Object value) throws SQLException;

    public ResultSet execute() throws SQLException;

    public ResultSet getResultSet();

    public void setResultSet(ResultSet set);

    public void close();

    public void setTable(String table);

    public String getTable();

}
