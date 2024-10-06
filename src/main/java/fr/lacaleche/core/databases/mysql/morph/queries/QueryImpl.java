package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;

import java.sql.Connection;

public abstract class QueryImpl<T> implements Query<T> {

    private final Class<T> clazz;
    private final Datastore datastore;
    private final SqlParser parser;

    public QueryImpl(Datastore datastore, Class<?> clazz) {
        this.datastore = datastore;
        this.clazz = (Class<T>) clazz;
        this.parser = Core.get().<SqlDatabase>getDatabase().getDefaultSqlParser();
    }

    @Override
    public Class<T> getClazz() {
        return this.clazz;
    }

    @Override
    public Connection getConnection() {
        return this.datastore.getDatabase().getConnection();
    }

    protected SqlParser getParser() {
        return this.parser;
    }

}
