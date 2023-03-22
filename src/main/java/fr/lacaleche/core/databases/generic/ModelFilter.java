package fr.lacaleche.core.databases.generic;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.interfaces.IModelFilter;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.ICountQuery;
import fr.lacaleche.core.databases.mysql.morph.interfaces.ISelectQuery;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.promises.Default;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ModelFilter<T extends Model> implements IModelFilter<T> {

    // Cache

    @Override
    public Stream<T> getFromCache(Class<T> clazz, Predicate<T> predicate) {
        Collection<T> cachedModel = Core.get().getModelManager().get(clazz);
        Stream<T> objects = cachedModel.stream();
        if (predicate != null) objects = objects.filter(predicate);
        return objects;
    }

    @Override
    public boolean checkCache(Class<T> clazz, Predicate<T> predicate) {
        return this.getFromCache(clazz, predicate).findAny().isPresent();
    }

    @Override
    public Stream<T> refreshOrGetCache(Class<T> clazz) {
        Core core = Core.get();
        ICountQuery<T> query = core.<SqlDatabase>getDatabase().getDatastore().count(clazz);
        Stream<T> objects = this.getFromCache(clazz, null);

        if (query.count() > objects.count()) {
            return Stream.empty();
        }

        objects.close();

        return this.getFromCache(clazz, null);
    }

    // Sql

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist, Object parent) {
        Core core = Core.get();
        List<T> objects = persist ? this.refreshOrGetCache(clazz).collect(Collectors.toList()) : Collections.emptyList();

        if (core.getDatabase() instanceof SqlDatabase && (!persist || objects.isEmpty())) {
            ISelectQuery<T> query = core.<SqlDatabase>getDatabase().getDatastore().find(clazz, parent, sqlPredicate);
            Logger.info("Query for Class : " + clazz.getSimpleName());
            if (predicate != null) objects = query.stream().filter(predicate).collect(Collectors.toList());
            else objects = query.stream().collect(Collectors.toList());

            if (persist) {
                objects.forEach(t -> {
                    SqlModel model = (SqlModel) t;
                    if (!this.checkCache(clazz, (tmp) -> ((SqlModel) tmp).getId() == model.getId())) model.insert();
                });
            }

            query.close();
        }

        return objects.stream();
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist, Object parent) {
        Stream<T> objects = this.getFromCache(clazz, predicate);
        T object;
        if (predicate != null) object = objects.filter(predicate).findFirst().orElse(null);
        else object = objects.findFirst().orElse(null);

        if (object == null) {
            objects = this.list(clazz, predicate, sqlPredicate, false, parent);
            object = objects.findFirst().orElse(null);

            if (object != null && persist) {
                object.insert();
            }
        }

        if (object != null) object.cancelExpiration();

        return object;
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def, boolean persist, Object parent) {
        T object = this.find(clazz, predicate, sqlPredicate, persist, parent);

        if (object == null) {
            object = def.resolve();
        }

        return object;
    }

    // Aliases

    /**
     * Find
     * */

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate) {
        return this.find(clazz, predicate, null, true, null);
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate, Object parent) {
        return this.find(clazz, predicate, null, true, parent);
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate, boolean persist) {
        return this.find(clazz, predicate, null, persist, null);
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate, boolean persist, Object parent) {
        return this.find(clazz, predicate, null, persist, parent);
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate) {
        return this.find(clazz, predicate, sqlPredicate, true, null);
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Object parent) {
        return this.find(clazz, predicate, sqlPredicate, true, parent);
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist) {
        return this.find(clazz, predicate, sqlPredicate, persist, null);
    }

    /**
     * Find or default
     * */

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def) {
        return this.findOrDefault(clazz, predicate, null, def, true, null);
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def, Object parent) {
        return this.findOrDefault(clazz, predicate, null, def, true, parent);
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def, boolean persist) {
        return this.findOrDefault(clazz, predicate, null, def, persist, null);
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def, boolean persist, Object parent) {
        return this.findOrDefault(clazz, predicate, null, def, persist, parent);
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def) {
        return this.findOrDefault(clazz, predicate, sqlPredicate, def, true, null);
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def, Object parent) {
        return this.findOrDefault(clazz, predicate, sqlPredicate, def, true, parent);
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def, boolean persist) {
        return this.findOrDefault(clazz, predicate, sqlPredicate, def, persist, null);
    }

    /**
     * List
     * */

    @Override
    public Stream<T> list(Class<T> clazz) {
        return this.list(clazz, null, null, false, null);
    }

    @Override
    public Stream<T> list(Class<T> clazz, boolean persist) {
        return this.list(clazz, null, null, persist, null);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Object parent) {
        return this.list(clazz, null, null, false, parent);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate) {
        return this.list(clazz, predicate, null, false, null);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate, Object parent) {
        return this.list(clazz, predicate, null, false, parent);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate, boolean persist) {
        return this.list(clazz, predicate, null, persist, null);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate, boolean persist, Object parent) {
        return this.list(clazz, predicate, null, persist, parent);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate) {
        return this.list(clazz, predicate, sqlPredicate, false, null);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Object parent) {
        return this.list(clazz, predicate, sqlPredicate, false, parent);
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, boolean persist) {
        return this.list(clazz, predicate, sqlPredicate, persist, null);
    }


}
