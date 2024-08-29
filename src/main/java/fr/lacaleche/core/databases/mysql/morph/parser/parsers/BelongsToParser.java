package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Insert;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Update;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.ClassMatcher;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class BelongsToParser<T> extends AbstractParser<T> {

    public BelongsToParser(Query<T> query, Object parent) {
        super(query, parent);
    }

    @Override
    public void apply(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);

        for (Field f : this.getBelongs()) {
            BelongsTo belongs = f.getAnnotation(BelongsTo.class);

            String columnName = belongs.column();
            if (columnName.isBlank() || columnName.equals("."))
                columnName = f.getName();

            Class<?> modelClazz = f.getType();

            Class<? extends ClassMatcher> classMatcher = belongs.classMatcher();
            if (classMatcher != ClassMatcher.class) {
                ClassMatcher<?> matcher = buildMatcher(classMatcher);
                if (matcher != null) modelClazz = (Class<?>) matcher.match(modelClazz);
            }

            Field idField = this.getIdField(f.getType());
            Id idAnnotation = idField.getAnnotation(Id.class);

            if (idAnnotation == null)
                continue;

            String idColumnName = idAnnotation.column();
            if (idColumnName.isBlank() || idColumnName.equals("."))
                idColumnName = idField.getName();

            int id = rs.getInt(this.toSnakeCase(columnName));
            if (id == 0) continue;

            if (this.getParent() != null) {
                if(f.getType() == this.getParent().getClass()) {
                    if (f.getType().isAssignableFrom(SqlModel.class) && this.getParent() instanceof SqlModel parentModel) {
                        if (parentModel.getId() == id) this.setValue(reflect, f.getName(), this.getParent());
                    } else {
                        this.setValue(reflect, f.getName(), this.getParent());
                    }
                    continue;
                }
            }

            String finalIdColumnName = idColumnName;
            SqlModel ref = new ModelFilter<SqlModel>().model((Class<SqlModel>) modelClazz).cache(model -> model.getId() == id).sql(sql -> sql.where(new Where(finalIdColumnName, id))).parent(t).getOne();
            if (ref == null) continue;

            this.setValue(reflect, f.getName(), ref);
        }
    }

    @Override
    public void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) {
        for (Field f : this.getBelongs()) {
            BelongsTo belongs = f.getAnnotation(BelongsTo.class);
            String column = belongs.column().isBlank() || belongs.column().equalsIgnoreCase(".") ? f.getName() : belongs.column();
            Object ref = reflect.get(f.getName());
            if (ref == null) continue ;

            builder.set(new Update(this.toSnakeCase(column), this.getReferenceId(ref)));
        }
    }

    @Override
    public void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder) {
        for (Field f : this.getBelongs()) {
            BelongsTo belongs = f.getAnnotation(BelongsTo.class);
            String column = belongs.column().isBlank() || belongs.column().equalsIgnoreCase(".") ? f.getName() : belongs.column();
            Object ref = reflect.get(f.getName());
            if (ref == null) continue ;

            builder.insert(new Insert(this.toSnakeCase(column), this.getReferenceId(ref)));
        }
    }

    public List<Field> getBelongs() {
        return this.getAnnotatedFields(BelongsTo.class);
    }

    private ClassMatcher<?> buildMatcher(Class<? extends ClassMatcher> clazz) {
        try {
            return clazz.getConstructor().newInstance();
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException | InvocationTargetException ignored) {}
        return null;
    }

}
