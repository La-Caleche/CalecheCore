package fr.lacaleche.core.databases.generic.interfaces;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.utils.promises.Default;

import java.util.function.Predicate;
import java.util.stream.Stream;

public interface IModelFilter<T extends Model> {

    /**
     * Find
     * */

    T find(Class<T> clazz, Predicate<T> predicate);

    T find(Class<T> clazz, Predicate<T> predicate, Object parent);

    T find(Class<T> clazz, Predicate<T> predicate, boolean persist);

    T find(Class<T> clazz, Predicate<T> predicate, boolean persist, Object parent);

    T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate);

    T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Object parent);

    T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist);

    T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist, Object parent);

    /**
     * Find or default
     * */

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def);

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def, Object parent);

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def, boolean persist);

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def, boolean persist, Object parent);

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def);

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def, Object parent);

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def, boolean persist);

    T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def, boolean persist, Object parent);

    /**
     * List
     * */

    Stream<T> list(Class<T> clazz);

    Stream<T> list(Class<T> clazz, boolean persist);

    Stream<T> list(Class<T> clazz, Object parent);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate, Object parent);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate, boolean persist);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate, boolean persist, Object parent);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Object parent);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist);

    Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist, Object parent);

    /**
     * Cache
     * */

    boolean checkCache(Class<T> clazz, Predicate<T> predicate);

    Stream<T> getFromCache(Class<T> clazz, Predicate<T> predicate);

    Stream<T> refreshOrGetCache(Class<T> clazz);

}
