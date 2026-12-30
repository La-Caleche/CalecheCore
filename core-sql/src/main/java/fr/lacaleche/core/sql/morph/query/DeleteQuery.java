package fr.lacaleche.core.sql.morph.query;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.DeleteQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Where;

final class DeleteQuery<T extends SqlModel> extends Query<T> {

    private final T model;
    private final DeleteQueryBuilder<T> builder = new DeleteQueryBuilder<>(this);

    DeleteQuery(Datastore datastore, T model) {
        super(datastore, Datastore.classOf(model));
        this.model = model;
        this.builder.delete(ModelAnnotations.table(this.getClazz())).where(new Where("id", model.getId()));
    }

    void run() {
        try (this.builder) {
            this.builder.execute();
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
        this.model.deleted();
    }
}
