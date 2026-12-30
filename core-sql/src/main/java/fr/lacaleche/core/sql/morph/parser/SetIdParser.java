package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.Id;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Reads the id, then puts the model in the cache. It does so before the other parsers run: two models that point at each
 * other find each other there, instead of being read for ever.
 */
public final class SetIdParser extends AbstractParser {

    @Override
    public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) throws SQLException {
        Field field = ModelAnnotations.idField(query.getClazz());
        String column = ModelAnnotations.idColumn(query.getClazz());

        Object id = switch (field.getAnnotation(Id.class).type()) {
            case UUID -> rows.getObject(column, UUID.class);
            case AUTO_INCREMENT -> rows.getInt(column);
            case CUSTOM -> rows.getString(column);
        };

        this.setValue(Reflect.on(model), field.getName(), id);
        model.cache();
    }
}
