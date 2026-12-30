package fr.lacaleche.core.sql.morph.query;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.Consumer;

final class CountQuery<T extends SqlModel> extends Query<T> {

    private static final Logger LOGGER = LoggerFactory.getLogger(CountQuery.class);

    private final SelectQueryBuilder<T> builder = new SelectQueryBuilder<>(this);

    CountQuery(Datastore datastore, Class<T> model, Consumer<SelectQueryBuilder<T>> sql) {
        super(datastore, model);
        this.builder.select("COUNT(*)").from(ModelAnnotations.table(model));
        if (sql != null) sql.accept(this.builder);
    }

    int run() {
        try (this.builder) {
            ResultSet rows = this.builder.execute();
            return rows.next() ? rows.getInt(1) : 0;
        } catch (SQLException exception) {
            LOGGER.error("The {} could not be counted, 0 is given instead", this.getClazz().getSimpleName(), exception);
            return 0;
        }
    }
}
