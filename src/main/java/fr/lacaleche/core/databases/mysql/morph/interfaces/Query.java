package fr.lacaleche.core.databases.mysql.morph.interfaces;

import com.mysql.cj.xdevapi.SqlResult;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;

import java.sql.Connection;
import java.sql.ResultSet;
import java.util.stream.Stream;

public interface Query<T> {

    public Class<T> getClazz();

    public SqlQueryBuilder<T> getBuilder();

    public Connection getConnection();

    public void close();

   public void execute();

}
