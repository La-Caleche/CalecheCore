package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.sql.Connection;
import java.util.stream.Stream;

public abstract class QueryImpl<T> implements Query<T> {

    private final Class<T> clazz;
    private final Datastore datastore;

    public QueryImpl(Datastore datastore, Class<T> clazz) {
        this.datastore = datastore;
        this.clazz = clazz;
    }

    @Override
    public Class<T> getClazz() {
        return this.clazz;
    }

    @Override
    public Connection getConnection() {
        return this.datastore.getDatabase().getConnection();
    }

}
