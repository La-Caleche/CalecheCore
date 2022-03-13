package fr.lacaleche.core.databases.mysql.morph.interfaces;

import com.mysql.cj.xdevapi.SqlResult;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;

import java.sql.Connection;
import java.util.stream.Stream;

public interface Query<T> {

    public Class<T> getClazz();

    public SqlQueryBuilder<T> getBuilder();

    public Connection getConnection();

    public Stream<T> stream();

}
