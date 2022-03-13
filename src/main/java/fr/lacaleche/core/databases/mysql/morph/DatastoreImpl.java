package fr.lacaleche.core.databases.mysql.morph;

import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.morph.builder.QueryImpl;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.queries.SelectQuery;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.util.List;

public class DatastoreImpl implements Datastore {

    private SqlDatabase database;

    public DatastoreImpl(SqlDatabase database) {
        this.database = database;
    }

    @Override
    public <T> Query<T> find(Class<T> tClass) {
        return new SelectQuery<>(this, tClass);
    }

    @Override
    public <T> void insert(List<T> entities) {

    }

    @Override
    public <T> T save(T entity) {
        return null;
    }

    @Override
    public SqlDatabase getDatabase() {
        return database;
    }
}
