package fr.lacaleche.core.databases.mysql.morph.interfaces;

import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;

import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public interface Datastore {

    <T extends Model> ISelectQuery<T> find(Class<T> clazz);

    <T extends Model> ISelectQuery<T> find(Class<T> clazz, Object parent);

    <T extends Model> ISelectQuery<T> find(Class<T> clazz, Object parent, SqlPredicate<T> sqlPredicate);

    <T extends Model> ISelectQuery<T> find(Class<T> clazz, SqlPredicate<T> sqlPredicate);

    <T extends Model> void insert(List<T> entities);

    <T extends Model> T save(T entity);

    <T extends Model> void delete(T entity);

    <T extends Model> ICountQuery<T> count(Class<T> clazz);

    <T extends Model> ICountQuery<T> count(Class<T> clazz, SqlPredicate<T> sqlPredicate);

    public SqlDatabase getDatabase();

}
