package fr.lacaleche.core.sql.morph.query;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.Update;
import fr.lacaleche.core.sql.morph.builder.UpdateQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Where;
import org.joor.Reflect;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/** Writes every column of a model, whichever changed. */
final class UpdateQuery<T extends SqlModel> extends Query<T> {

    private final T model;
    private final UpdateQueryBuilder<T> builder = new UpdateQueryBuilder<>(this);

    UpdateQuery(Datastore datastore, T model) {
        super(datastore, Datastore.classOf(model));
        this.model = model;
        this.builder.update(ModelAnnotations.table(this.getClazz()));
        this.database().parser().updateQuery(Reflect.on(model), this.builder);
        // The model's own updated_at is already in the query, with its old value: MySQL keeps the last one.
        this.builder.set(new Update("updated_at", Timestamp.valueOf(LocalDateTime.now())));
        this.builder.where(new Where("id", model.getId()));
    }

    void run() {
        try (this.builder) {
            this.builder.execute();
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
        this.model.saved();
    }
}
