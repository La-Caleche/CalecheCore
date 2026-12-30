package fr.lacaleche.core.sql.morph.query;

import fr.lacaleche.core.sql.Database;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;

import java.util.Set;
import java.util.function.Consumer;

/**
 * Sends the queries about models. It knows nothing of the cache, nor of who listens: {@link Database} and
 * {@link SqlModel} are what to use, but for {@link #count}.
 *
 * <p>A query MySQL refuses is a {@code RuntimeException}, with the {@code SQLException} as its cause.
 */
public final class Datastore {

    private final Database database;

    public Datastore(Database database) {
        this.database = database;
    }

    public Database database() {
        return this.database;
    }

    /**
     * @param sql completes the query, null to read the whole table
     * @return the models that say they are valid, in no order
     */
    public <T extends SqlModel> Set<T> find(Class<T> model, Consumer<SelectQueryBuilder<T>> sql) {
        return new SelectQuery<>(this, model, sql).run();
    }

    public <T extends SqlModel> int count(Class<T> model) {
        return this.count(model, null);
    }

    /**
     * @param sql completes the query, null to count the whole table
     * @return 0 too when MySQL refuses the query, which is told in the logs
     */
    public <T extends SqlModel> int count(Class<T> model, Consumer<SelectQueryBuilder<T>> sql) {
        return new CountQuery<>(this, model, sql).run();
    }

    /** Then calls the model's {@code inserted()}. */
    public void insert(SqlModel model) {
        model.refuseHalfRead("inserted");
        new InsertQuery<>(this, model).run();
    }

    /** Then calls the model's {@code saved()}, or {@code inserted()} when it had no id. */
    public void save(SqlModel model) {
        if (model.getId() == 0) {
            this.insert(model);
            return;
        }

        model.refuseHalfRead("saved");
        new UpdateQuery<>(this, model).run();
    }

    /** Then calls the model's {@code deleted()}. */
    public void delete(SqlModel model) {
        // The id is enough to delete a row.
        if (model.getId() == 0) model.refuseHalfRead("deleted");
        new DeleteQuery<>(this, model).run();
    }

    /** Reads a model again, into itself. */
    public void refresh(SqlModel model) {
        SelectQuery.refresh(this, model).run();
    }

    @SuppressWarnings("unchecked") // The class of an object is the class of a T.
    static <T extends SqlModel> Class<T> classOf(T model) {
        return (Class<T>) model.getClass();
    }
}
