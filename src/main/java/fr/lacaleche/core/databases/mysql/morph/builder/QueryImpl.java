package fr.lacaleche.core.databases.mysql.morph.builder;

import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.Connection;
import java.util.stream.Stream;

public abstract class QueryImpl<T> implements Query<T> {

    private Class<T> clazz;
    private SqlQueryBuilder<T> builder;
    private Datastore datastore;

    public QueryImpl(Datastore datastore, Class<T> clazz) {
        this.datastore = datastore;
        this.clazz = clazz;
        this.builder = new SqlQueryBuilder<T>(this);
    }

    @Override
    public Class<T> getClazz() {
        return this.clazz;
    }

    @Override
    public SqlQueryBuilder<T> getBuilder() {
        return builder;
    }

    @Override
    public Connection getConnection() {
        return this.datastore.getDatabase().getConnection();
    }

}
