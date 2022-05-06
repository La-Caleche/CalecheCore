package fr.lacaleche.core.databases.mysql.morph;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.*;
import fr.lacaleche.core.databases.mysql.morph.queries.CountQuery;
import fr.lacaleche.core.databases.mysql.morph.queries.InsertQuery;
import fr.lacaleche.core.databases.mysql.morph.queries.SelectQuery;
import fr.lacaleche.core.databases.mysql.morph.queries.UpdateQuery;
import fr.lacaleche.core.utils.Logger;

import java.util.Arrays;
import java.util.List;

public class DatastoreImpl implements Datastore {

    private final SqlDatabase database;

    public DatastoreImpl(SqlDatabase database) {
        this.database = database;
    }

    @Override
    public <T extends Model> ISelectQuery<T> find(Class<T> clazz) {
        return this.find(clazz, null);
    }

    @Override
    public <T extends Model> ISelectQuery<T> find(Class<T> clazz, Object parent) {
        return this.find(clazz, parent, null);
    }

    @Override
    public <T extends Model> ISelectQuery<T> find(Class<T> clazz, SqlPredicate<T> sqlPredicate) {
        return this.find(clazz, null, sqlPredicate);
    }

    @Override
    public <T extends Model> ISelectQuery<T> find(Class<T> clazz, Object parent, SqlPredicate<T> sqlPredicate) {
        return new SelectQuery<>(clazz, this, parent, sqlPredicate);
    }

    @Override
    public <T extends Model> void insert(List<T> entities) {
        entities.forEach(entity -> new InsertQuery<>(this, entity));
    }

    @Override
    public <T extends Model> T save(T entity) {
        ISqlModel sqlModel = (ISqlModel) entity;
        if (sqlModel.getId() == 0) {
            this.insert(List.of(entity));
            return entity;
        }
        new UpdateQuery<>(this, entity);
        return entity;
    }

    @Override
    public <T extends Model> ICountQuery<T> count(Class<T> clazz) {
        return this.count(clazz, null);
    }

    @Override
    public <T extends Model> ICountQuery<T> count(Class<T> clazz, SqlPredicate<T> sqlPredicate) {
        if (sqlPredicate == null) return new CountQuery<>(clazz, this);
        return new CountQuery<>(clazz, this, sqlPredicate);
    }

    @Override
    public SqlDatabase getDatabase() {
        return database;
    }

}
