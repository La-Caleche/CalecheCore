package fr.lacaleche.core.databases.generic.interfaces;

import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.utils.promises.Default;

import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;

public interface IModelFilter<T extends Model> {

    public T find(Class<T> clazz, Predicate<T> predicate);

    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def);

    public T findWithSql(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate);

    public T findWithSqlOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def);

    public Stream<T> list(Class<T> clazz, Predicate<T> predicate);

    public Stream<T> listWithSql(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate);

    public boolean checkCache(Class<T> clazz, Predicate<T> predicate);

    public Stream<T> getFromCache(Class<T> clazz, Predicate<T> predicate);

}
