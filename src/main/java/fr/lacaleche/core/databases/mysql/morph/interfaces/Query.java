package fr.lacaleche.core.databases.mysql.morph.interfaces;

import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;

import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;
import java.sql.SQLException;

public interface Query<T> {

    Class<T> getClazz();

    SqlQueryBuilder<T> getBuilder();

    Connection getConnection();

    void close();

    void execute() throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException;

}
