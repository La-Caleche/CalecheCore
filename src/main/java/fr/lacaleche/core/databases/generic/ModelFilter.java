package fr.lacaleche.core.databases.generic;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.interfaces.IModelFilterBuilder;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.ISelectQuery;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.promises.Default;

import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ModelFilter<T extends Model> implements IModelFilterBuilder<T> {

    private Class<T> model;
    private Predicate<T> cache;
    private SqlPredicate<T> sql;
    private Default<T> def;
    private Object parent;
    private boolean disableSql = false;

    @Override
    public IModelFilterBuilder<T> model(Class<T> clazz) {
        this.model = clazz;
        return this;
    }

    @Override
    public IModelFilterBuilder<T> cache(Predicate<T> predicate) {
        this.cache = predicate;
        return this;
    }

    @Override
    public IModelFilterBuilder<T> sql(SqlPredicate<T> sqlPredicate) {
        this.sql = sqlPredicate;
        return this;
    }

    @Override
    public IModelFilterBuilder<T> def(Default<T> tDefault) {
        this.def = tDefault;
        return this;
    }

    @Override
    public IModelFilterBuilder<T> parent(Object parent) {
        this.parent = parent;
        return this;
    }

    @Override
    public IModelFilterBuilder<T> disableSql() {
        this.disableSql = true;
        return this;
    }

    @Override
    public Stream<T> getAll() {
        Core core = Core.get();

        if (cache != null) {
            Set<T> cached = Core.get().getModelManager().get(model).stream().filter(cache).collect(Collectors.toUnmodifiableSet());
            if (cached.size() > 0) {
                return cached.stream();
            }
        }

        if (disableSql && sql != null) Logger.warn("You are trying to disable sql but you have a sql predicate");

        if (!disableSql) {
            ISelectQuery<T> query = core.<SqlDatabase>getDatabase().getDatastore().find(model, parent, sql);
            Stream<T> streamResult = query.stream();
            Set<T> result = cache != null ?
                    streamResult.filter(cache).collect(Collectors.toUnmodifiableSet()) :
                    streamResult.collect(Collectors.toUnmodifiableSet());

            if (result.size() > 0) {
                result.forEach(Model::cache);
                return result.stream();
            }
        }

        return Stream.empty();
    }

    @Override
    public T getOne() {
        Core core = Core.get();

        Set<T> all = this.getAll().collect(Collectors.toUnmodifiableSet());
        if (all.size() > 0) {
            return all.iterator().next();
        }

        if (def != null) return def.resolve();
        return null;
    }

    @Override
    public Stream<T> getN(int n) {
        return this.getAll().limit(n);
    }

}
