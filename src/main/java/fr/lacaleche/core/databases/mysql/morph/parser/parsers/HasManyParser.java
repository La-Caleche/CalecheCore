package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.models.annotations.HasMany;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import fr.lacaleche.core.utils.logger.Logger;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class HasManyParser<T> extends AbstractParser<T> {

    public HasManyParser(Query<T> query, Object parent) {
        super(query, parent);
    }

    @Override
    public void apply(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getIdField();
        int tId = reflect.get(idField.getName());

        for (Field f : this.getHasMany()) {
            HasMany hasMany = f.getAnnotation(HasMany.class);
            Class<?> clazz = f.getType();

            if (!(clazz.isAssignableFrom(List.class) || clazz.isAssignableFrom(Set.class) || clazz.isAssignableFrom(Stream.class) || clazz.isAssignableFrom(Collection.class))) {
                Logger.warning("%s is not supported yet. Please use List, Set, Stream or Collection", clazz.getName());
                continue;
            }

            Field hasManyIdField = this.getIdField(hasMany.clazz());
            Id idAnnotation = hasManyIdField.getAnnotation(Id.class);

            if (idAnnotation == null)
                continue;

            String idColumnName = idAnnotation.column();
            if (idColumnName.isBlank() || idColumnName.equals("."))
                idColumnName = hasManyIdField.getName();
            final String finalIdColumnName = idColumnName;

            if (hasMany.table().isEmpty()) {
                Stream<SqlModel> models = new ModelFilter<SqlModel>().model((Class<SqlModel>) hasMany.clazz()).parent(t).cache(model -> {
                    Reflect modelReflect = Reflect.on(model);
                    String field = hasMany.field();

                    if (modelReflect.fields().containsKey(field))
                        return this.compareIdWithField(modelReflect, field, tId);

                    field = this.searchField(field, model);
                    if (field == null) return false;

                    return this.compareIdWithField(modelReflect, field, tId);
                }).sql(sql -> sql.where(new Where(hasMany.field(), tId))).getAll();
                List<SqlModel> refs = models.collect(Collectors.toList());

                this.setValue(reflect, f.getName(), refs.isEmpty() ? new ArrayList<>() : refs);
                continue;
            }

            List<Integer> ids = this.getHasManyIds(hasMany, tId);

            if (ids.isEmpty()) {
                this.setValue(reflect, f.getName(), new ArrayList<>());
                continue;
            }

            this.checkBelongs(hasMany, ids);

            Stream<SqlModel> models = new ModelFilter<SqlModel>().model((Class<SqlModel>) hasMany.clazz()).parent(t).cache(model -> ids.contains(model.getId())).sql(sql -> sql.where(new Where.In(finalIdColumnName, ids))).getAll();
            List<SqlModel> refs = models.collect(Collectors.toList());

            this.setValue(reflect, f.getName(), refs);
        }
    }

    private boolean compareIdWithField(Reflect reflect, String field, int id) {
        Object result = reflect.get(field);
        if (result == null) return false;

        if (result instanceof Integer integer)
            return integer == id;
        else if (result instanceof SqlModel sqlModel)
            return sqlModel.getId() == id;
        else if (result instanceof String string)
            return Integer.parseInt(string) == id;
        return false;
    }

    private void checkBelongs(HasMany hasMany, List<Integer> ids) {
        Class<SqlModel> hasManyClazz = (Class<SqlModel>) hasMany.clazz();
        if (!this.getAnnotatedFields(hasManyClazz, BelongsTo.class).isEmpty()) {
            Logger.info("BelongsTo not empty for " + hasManyClazz.getName());
            for (Field bField : this.getAnnotatedFields(hasManyClazz, BelongsTo.class)) {
                BelongsTo belongsTo = bField.getAnnotation(BelongsTo.class);
                new ModelFilter<SqlModel>().model((Class<SqlModel>) bField.getType()).sql(sql -> sql.where(new Where.In(belongsTo.column(), ids))).getAll();
            }
        }
    }

    private String searchField(String dbName, Object object) {
        Class<?> clazz = object.getClass();

        if (!this.getAnnotatedFields(clazz, BelongsTo.class).isEmpty()) {
            for (Field bField : this.getAnnotatedFields(clazz, BelongsTo.class)) {
                BelongsTo belongsTo = bField.getAnnotation(BelongsTo.class);
                if (belongsTo.column().equals(dbName))
                    return bField.getName();
            }
        } else if (!this.getAnnotatedFields(clazz, Property.class).isEmpty()) {
            for (Field bField : this.getAnnotatedFields(clazz, Property.class)) {
                Property property = bField.getAnnotation(Property.class);
                if (property.column().equals(dbName))
                    return bField.getName();
            }
        }
        return null;
    }

    private List<Integer> getHasManyIds(HasMany hasMany, int tId) throws SQLException {
        return this.getHasManyIds(hasMany.table(), hasMany.field(), hasMany.targetField(), tId);
    }

    private List<Integer> getHasManyIds(String table, String field, String targetField, int tId) throws SQLException {
        final Core core = Core.get();
        SimpleQuery<SqlModel> simpleQuery = new SimpleQuery<>(core.<SqlDatabase>getDatabase().getDatastore());
        SelectQueryBuilder<SqlModel> queryBuilder = new SelectQueryBuilder<>(simpleQuery);
        List<Integer> ids = new ArrayList<>();

        queryBuilder.select("*").from(table).where(new Where(field, tId));

        ResultSet set = queryBuilder.execute();
        while (set.next()) {
            ids.add(set.getInt(targetField));
        }
        queryBuilder.close();

        return ids;
    }

    public List<Field> getHasMany() {
        return this.getAnnotatedFields(HasMany.class);
    }

}
