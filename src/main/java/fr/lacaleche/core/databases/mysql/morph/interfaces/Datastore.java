package fr.lacaleche.core.databases.mysql.morph.interfaces;

import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.mysql.SqlDatabase;

import java.util.List;

public interface Datastore {

    <T> Query<T> find(Class<T> tClass);

    <T> void insert(List<T> entities);

    <T> T save(T entity);

    public SqlDatabase getDatabase();

}
