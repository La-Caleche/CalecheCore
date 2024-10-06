package fr.lacaleche.core.databases.generic;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.interfaces.IModelFilterBuilder;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.ISelectQuery;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.promises.Default;

import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ModelFilter<T extends Model> implements IModelFilterBuilder<T> {

    private Class<? extends T> model;
    private Predicate<T> cache;
    private SqlPredicate<T> sql;
    private Default<T> def;
    private Object parent;
    private boolean disableSql = false;
    private boolean saveInCache = false;

    @Override
    public IModelFilterBuilder<T> model(Class<? extends T> clazz) {
        this.model = clazz;
        return this;
    }

    @Override
    public IModelFilterBuilder<T> modelFromUnknown(Class<?> clazz) {
        if (!SqlModel.class.isAssignableFrom(clazz)) {
            Logger.error("The class %s is not a model", clazz.getName());
            return this;
        }
        this.model = (Class<? extends T>) clazz;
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
    public IModelFilterBuilder<T> saveInCache() {
        this.saveInCache = true;
        return this;
    }

    @Override
    public Stream<T> getAll() {
        final Core core = Core.get();

        if (cache != null) {
            final Set<T> cached = Core.get().getModelManager().get(model).stream().filter(cache).collect(Collectors.toUnmodifiableSet());
            if (!cached.isEmpty()) {
                return cached.stream();
            }
        }

        if (disableSql && sql != null) Logger.warning("You are trying to disable sql but you have defined an sql predicate");

        if (!disableSql) {
            final ISelectQuery<T> query = core.<SqlDatabase>getDatabase().getDatastore().find((Class<T>) model, parent, sql);
            final Stream<T> streamResult = query.stream();
            final Set<T> result = cache != null ?
                    streamResult.filter(cache).collect(Collectors.toUnmodifiableSet()) :
                    streamResult.collect(Collectors.toUnmodifiableSet());

            if (!result.isEmpty()) {
                if (this.saveInCache) result.forEach(Model::cache);
                return result.stream();
            }
        }

        return Stream.empty();
    }

    @Override
    public T getOne() {
        final Set<T> all = this.getAll().collect(Collectors.toUnmodifiableSet());
        if (!all.isEmpty()) {
            final T t = all.iterator().next();
            if (this.saveInCache) t.cache();
            return t;
        }

        if (def != null) {
            final T t = def.resolve();
            if (this.saveInCache) t.cache();
            return t;
        }
        return null;
    }

    @Override
    public <X extends Throwable> T getOneOrThrow(Supplier<? extends X> exceptionSupplier) throws X {
        final T one = getOne();
        if (one == null)
            throw exceptionSupplier.get();
        return one;
    }

    @Override
    public Stream<T> getN(int n) {
        return this.getAll().limit(n);
    }

}
