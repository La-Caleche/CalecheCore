package fr.lacaleche.core.sql.morph.query;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import org.joor.Reflect;

import java.sql.ResultSet;

final class InsertQuery<T extends SqlModel> extends Query<T> {

    private final T model;
    private final InsertQueryBuilder<T> builder = new InsertQueryBuilder<>(this);

    InsertQuery(Datastore datastore, T model) {
        super(datastore, Datastore.classOf(model));
        this.model = model;
        this.builder.into(ModelAnnotations.table(this.getClazz()));
        this.database().parser().insertQuery(Reflect.on(model), this.builder);
    }

    void run() {
        try (this.builder) {
            ResultSet ids = this.builder.execute();
            if (ids.next()) Reflect.on(this.model).set(ModelAnnotations.idField(this.getClazz()).getName(), ids.getInt(1));
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
        this.model.inserted();
    }
}
