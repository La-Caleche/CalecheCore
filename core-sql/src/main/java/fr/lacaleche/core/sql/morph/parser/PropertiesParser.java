package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.Property;
import fr.lacaleche.core.sql.morph.builder.Insert;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Update;
import fr.lacaleche.core.sql.morph.builder.UpdateQueryBuilder;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class PropertiesParser extends AbstractParser {

    @Override
    public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) throws SQLException {
        Reflect reflect = Reflect.on(model);
        for (Field field : ModelAnnotations.fields(query.getClazz(), Property.class))
            this.setValue(reflect, field.getName(), rows.getObject(this.column(field)));
    }

    @Override
    public <T> void updateQuery(Reflect model, UpdateQueryBuilder<T> builder) {
        for (Field field : ModelAnnotations.fields(builder.getQuery().getClazz(), Property.class))
            builder.set(new Update(this.column(field), model.get(field.getName())));
    }

    @Override
    public <T> void insertQuery(Reflect model, InsertQueryBuilder<T> builder) {
        for (Field field : ModelAnnotations.fields(builder.getQuery().getClazz(), Property.class))
            builder.insert(new Insert(this.column(field), model.get(field.getName())));
    }

    private String column(Field field) {
        return this.column(field, field.getAnnotation(Property.class).column());
    }
}
