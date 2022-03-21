package fr.lacaleche.core.databases.mysql.morph;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.*;
import fr.lacaleche.core.databases.mysql.morph.queries.InsertQuery;
import fr.lacaleche.core.databases.mysql.morph.queries.SelectQuery;
import fr.lacaleche.core.databases.mysql.morph.queries.UpdateQuery;

import java.util.Arrays;
import java.util.List;

public class DatastoreImpl implements Datastore {

    private SqlDatabase database;

    public DatastoreImpl(SqlDatabase database) {
        this.database = database;
    }

    @Override
    public <T extends Model> ISelectQuery<T> find(Class<T> clazz) {
        return new SelectQuery<>(clazz, this);
    }

    @Override
    public <T extends Model> ISelectQuery<T> find(Class<T> clazz, SqlPredicate<T> sqlPredicate) {
        return new SelectQuery<>(clazz, this, sqlPredicate);
    }

    @Override
    public <T extends Model> void insert(List<T> entities) {
        entities.forEach(entity -> {
            IInsertQuery<T> insertQuery = new InsertQuery<T>(this, entity);
        });
    }

    @Override
    public <T extends Model> T save(T entity) {
        ISqlModel sqlModel = (ISqlModel) entity;
        if (sqlModel.getId() == 0) {
            this.insert(Arrays.asList(entity));
            return entity;
        }
        IUpdateQuery<T> updateQuery = new UpdateQuery<>(this, entity);
        return entity;
    }

    @Override
    public SqlDatabase getDatabase() {
        return database;
    }

}
