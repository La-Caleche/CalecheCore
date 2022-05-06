package fr.lacaleche.core.databases.mysql.morph.interfaces;

import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;

import java.sql.Connection;

public interface Query<T> {

    Class<T> getClazz();

    SqlQueryBuilder<T> getBuilder();

    Connection getConnection();

    void close();

    void execute();

}
