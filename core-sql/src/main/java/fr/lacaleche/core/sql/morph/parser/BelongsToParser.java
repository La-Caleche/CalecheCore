package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.BelongsTo;
import fr.lacaleche.core.sql.morph.builder.Insert;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Update;
import fr.lacaleche.core.sql.morph.builder.UpdateQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Where;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;

/** The only parser that reads a model as the class a platform matches with the field's. */
public final class BelongsToParser extends AbstractParser {

    @Override
    public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) throws SQLException {
        Reflect reflect = Reflect.on(model);

        for (Field field : ModelAnnotations.fields(query.getClazz(), BelongsTo.class)) {
            String idColumn = ModelAnnotations.idColumn(field.getType());
            int id = rows.getInt(this.column(field));
            if (id == 0) continue;

            Class<? extends SqlModel> matched = query.database().matches().match(field.getType()).asSubclass(SqlModel.class);
            SqlModel found = query.database().<SqlModel>filter(matched)
                    .cache(cached -> cached.getId() == id)
                    .sql(sql -> sql.where(new Where(idColumn, id)))
                    .getOne();
            this.setValue(reflect, field.getName(), found);
        }
    }

    @Override
    public <T> void updateQuery(Reflect model, UpdateQueryBuilder<T> builder) {
        for (Field field : ModelAnnotations.fields(builder.getQuery().getClazz(), BelongsTo.class)) {
            Object other = model.get(field.getName());
            if (other != null) builder.set(new Update(this.column(field), this.idOf(other)));
        }
    }

    @Override
    public <T> void insertQuery(Reflect model, InsertQueryBuilder<T> builder) {
        for (Field field : ModelAnnotations.fields(builder.getQuery().getClazz(), BelongsTo.class)) {
            Object other = model.get(field.getName());
            if (other != null) builder.insert(new Insert(this.column(field), this.idOf(other)));
        }
    }

    private String column(Field field) {
        return this.column(field, field.getAnnotation(BelongsTo.class).column());
    }

    private int idOf(Object model) {
        return Reflect.on(model).get(ModelAnnotations.idField(model.getClass()).getName());
    }
}
