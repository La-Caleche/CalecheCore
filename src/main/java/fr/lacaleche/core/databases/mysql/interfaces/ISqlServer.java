package fr.lacaleche.core.databases.mysql.interfaces;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public interface ISqlServer {

    void close(PreparedStatement statement, ResultSet set);

    void close(PreparedStatement statement);

    void close(ResultSet set);

    ResultSet get(String table, String where, String... args);

    ResultSet set(String table, String columns, String... args);

    ResultSet delete(String table, String where, String... args);

    ResultSet selectAll(String table);

    ResultSet query(String query, String... args);

    ResultSet queryUpdate(String query, String... args);

    boolean exist(String table, String where, String... args);

    String parseObject(Object object);


}
