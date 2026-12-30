package fr.lacaleche.core.sql.morph.query;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Where;
import fr.lacaleche.core.sql.morph.parser.SqlParser;

import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Reads models: new ones, or one that exists already. */
final class SelectQuery<T extends SqlModel> extends Query<T> {

    private final SelectQueryBuilder<T> builder = new SelectQueryBuilder<>(this);
    private final Supplier<T> target;

    SelectQuery(Datastore datastore, Class<T> model, Consumer<SelectQueryBuilder<T>> sql) {
        this(datastore, model, () -> datastore.database().parser().instantiate(model), sql);
    }

    private SelectQuery(Datastore datastore, Class<T> model, Supplier<T> target, Consumer<SelectQueryBuilder<T>> sql) {
        super(datastore, model);
        this.target = target;
        this.builder.select("*").from(ModelAnnotations.table(model));
        if (sql != null) sql.accept(this.builder);
    }

    static <T extends SqlModel> SelectQuery<T> refresh(Datastore datastore, T model) {
        return new SelectQuery<>(datastore, Datastore.classOf(model), () -> model, sql -> sql.where(new Where("id", model.getId())));
    }

    Set<T> run() {
        SqlParser parser = this.database().parser();
        Set<T> models = new HashSet<>();

        try (this.builder) {
            ResultSet rows = this.builder.execute();
            while (rows.next()) {
                T model = this.target.get();
                parser.apply(rows, model, this);
                if (model.valid()) models.add(model);
            }
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
        return models;
    }
}
