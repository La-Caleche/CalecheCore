package fr.lacaleche.core.sql.filter;

import fr.lacaleche.core.sql.Database;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A search among the models of a class. When the cache is asked and has at least one that fits, the table is not read:
 * what is given is then what the cache has, which can be less than the table.
 *
 * <p>Models come in no order. An order in the query only chooses which ones a limit keeps.
 */
public final class ModelFilter<T extends SqlModel> {

    private static final Logger LOGGER = LoggerFactory.getLogger(ModelFilter.class);

    private final Database database;
    private final Class<T> model;
    private Predicate<T> cache;
    private Consumer<SelectQueryBuilder<T>> sql;
    private Supplier<T> def;
    private boolean disableSql;
    private boolean saveInCache;

    @SuppressWarnings("unchecked") // Every model of a subclass of T is a T, and nothing puts one in.
    public ModelFilter(Database database, Class<? extends T> model) {
        this.database = database;
        this.model = (Class<T>) model;
    }

    /** Looks in the cache first. The models read from the table must fit too. */
    public ModelFilter<T> cache(Predicate<T> predicate) {
        this.cache = predicate;
        return this;
    }

    /** Completes the query to the table, which reads every row otherwise. */
    public ModelFilter<T> sql(Consumer<SelectQueryBuilder<T>> sql) {
        this.sql = sql;
        return this;
    }

    /** What {@link #getOne} gives when it finds nothing. */
    public ModelFilter<T> def(Supplier<T> def) {
        this.def = def;
        return this;
    }

    /** Looks in the cache only. */
    public ModelFilter<T> disableSql() {
        this.disableSql = true;
        return this;
    }

    /** Keeps in the cache what is given. */
    public ModelFilter<T> saveInCache() {
        this.saveInCache = true;
        return this;
    }

    public Stream<T> getAll() {
        if (this.cache != null) {
            Set<T> cached = this.database.cache().get(this.model).stream().filter(this.cache).collect(Collectors.toUnmodifiableSet());
            if (!cached.isEmpty()) return cached.stream();
        }

        if (this.disableSql) {
            if (this.sql != null) LOGGER.warn("A search of {} has both sql() and disableSql(): the table is not read", this.model.getSimpleName());
            return Stream.empty();
        }

        Stream<T> read = this.database.datastore().find(this.model, this.sql).stream();
        Set<T> found = (this.cache == null ? read : read.filter(this.cache)).collect(Collectors.toUnmodifiableSet());
        if (this.saveInCache) found.forEach(SqlModel::cache);
        return found.stream();
    }

    public Stream<T> getN(int n) {
        return this.getAll().limit(n);
    }

    /** @return any of those that fit, or what {@link #def} gives, or null */
    public T getOne() {
        T one = this.getAll().findFirst().orElse(null);
        if (one == null && this.def != null) one = this.def.get();
        if (one != null && this.saveInCache) one.cache();
        return one;
    }

    public <X extends Throwable> T getOneOrThrow(Supplier<? extends X> exception) throws X {
        T one = this.getOne();
        if (one == null) throw exception.get();
        return one;
    }
}
