package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.Database;
import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.HasOne;
import fr.lacaleche.core.sql.morph.builder.Where;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public final class HasOneParser extends AbstractParser {

    @Override
    public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) throws SQLException {
        for (Field field : ModelAnnotations.fields(query.getClazz(), HasOne.class)) {
            Where condition = this.condition(field.getAnnotation(HasOne.class), model.getId(), query.database());
            if (condition == null) continue;

            SqlModel found = query.database().<SqlModel>filter(field.getAnnotation(HasOne.class).clazz())
                    .sql(sql -> sql.where(condition))
                    .getOne();
            this.setValue(Reflect.on(model), field.getName(), found);
        }
    }

    /** @return null when the joining table has nothing for this model */
    private Where condition(HasOne one, int id, Database database) throws SQLException {
        if (one.table().isEmpty()) return new Where(one.field(), id);

        List<Integer> ids = new JoinTable(one.table(), one.field(), one.targetField()).idsFor(id, database.datastore());
        return ids.isEmpty() ? null : new Where(ModelAnnotations.idColumn(one.clazz()), ids.getFirst());
    }
}
