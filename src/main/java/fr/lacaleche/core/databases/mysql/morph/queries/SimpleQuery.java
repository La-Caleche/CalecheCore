package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SimpleQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;

public class SimpleQuery<T> extends QueryImpl<T> {
    
    private SqlQueryBuilder<T> builder;

    public SimpleQuery(Datastore datastore) {
        this(datastore, null);
    }

    public SimpleQuery(Datastore datastore, Class<T> clazz) {
        super(datastore, clazz);
    }

    public void setBuilder(SqlQueryBuilder<T> builder) {
        this.builder = builder;
    }

    @Override
    public SqlQueryBuilder<T> getBuilder() {
        return this.builder;
    }

    @Override
    public void close() {
    }

    @Override
    public void execute() {
    }
}
