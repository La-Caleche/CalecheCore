package fr.lacaleche.core.databases.mysql.morph;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.*;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.queries.SelectQuery;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import fr.lacaleche.core.utils.Logger;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ObjectMapper<T> {

    private Query<T> query;

    public ObjectMapper(Query<T> query) {
        this.query = query;
    }

    public Class<T> getClazz() {
        return query.getClazz();
    }

    public T map(ResultSet rs) throws SQLException {
        Objenesis objenesis = new ObjenesisStd();
        T t = (T) objenesis.newInstance(this.getClazz());

        this.setId(rs, t);
        this.mapProperties(rs, t);
        this.mapBelongsTo(rs, t);
        this.mapHasMany(rs, t);

        return t;
    }

    private void setId(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getId(this.getClazz());
        Id idAnnotation = idField.getAnnotation(Id.class);

        if (idAnnotation == null)
            throw new RuntimeException("Class %s is not annotated with @Id".formatted(this.getClazz().getName()));

        String columnName = idAnnotation.column();
        if (columnName.isBlank() || columnName.equals("."))
            columnName = idField.getName();

        reflect.set(idField.getName(), rs.getInt(columnName));
    }

    private void mapProperties(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);

        for (Field f : this.getProperties()) {
            Property property = f.getAnnotation(Property.class);
            String columnName = property.column();
            if (columnName.isBlank() || columnName.equals("."))
                columnName = f.getName();

            reflect.set(f.getName(), rs.getObject(this.toSnakeCase(columnName)));
        }
    }

    private void mapBelongsTo(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);

        for (Field f : this.getBelongs()) {
            BelongsTo belongs = f.getAnnotation(BelongsTo.class);

            String columnName = belongs.column();
            if (columnName.isBlank() || columnName.equals("."))
                columnName = f.getName();

            Field idField = this.getId(f.getType());
            Id idAnnotation = idField.getAnnotation(Id.class);

            if (idAnnotation == null)
                continue;

            String idColumnName = idAnnotation.column();
            if (idColumnName.isBlank() || idColumnName.equals("."))
                idColumnName = idField.getName();

            int id = rs.getInt(this.toSnakeCase(columnName));
            if (id == 0) continue;

            String finalIdColumnName = idColumnName;
            SqlModel ref = new ModelFilter<SqlModel>().findWithSql((Class<SqlModel>) f.getType(), c -> c.getId() == id, (queryBuilder) -> queryBuilder.where(new Where(finalIdColumnName, id)));
            if (ref == null) continue;

            reflect.set(f.getName(), ref);
        }
    }

    private void mapHasMany(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getId(this.getClazz());
        int tId = (int) reflect.get(idField.getName());

        for (Field f : this.getHasMany()) {
            HasMany hasMany = f.getAnnotation(HasMany.class);
            Class<?> clazz = f.getType();
            String table = hasMany.table();
            List<SqlModel> refs = new ArrayList<>();

            if (!(clazz.isAssignableFrom(List.class) || clazz.isAssignableFrom(Set.class) || clazz.isAssignableFrom(Stream.class) || clazz.isAssignableFrom(Collection.class))) {
                Logger.warn("%s is not supported yet. Please use List, Set, Stream or Collection", clazz.getName());
                continue;
            }

            Field hasManyIdField = this.getId(hasMany.type());
            Id idAnnotation = hasManyIdField.getAnnotation(Id.class);

            if (idAnnotation == null)
                continue;

            String idColumnName = idAnnotation.column();
            if (idColumnName.isBlank() || idColumnName.equals("."))
                idColumnName = hasManyIdField.getName();
            String finalIdColumnName = idColumnName;

            List<Integer> ids = this.getHasManyIds(hasMany, tId);

            for (Integer id : ids) {
                SqlModel ref = new ModelFilter<SqlModel>().findWithSql((Class<SqlModel>) hasMany.type(), c -> c.getId() == id, (queryBuilder) -> queryBuilder.where(new Where(finalIdColumnName, id)));
                refs.add(ref);
            }

            reflect.set(f.getName(), refs);
        }
    }

    private List<Integer> getHasManyIds(HasMany hasMany, int tId) throws SQLException {
        CalecheCore<SqlDatabase> core = CalecheCore.get();
        SimpleQuery<SqlModel> simpleQuery = new SimpleQuery<>(core.getDatabase().getDatastore());
        SelectQueryBuilder<SqlModel> queryBuilder = new SelectQueryBuilder<>(simpleQuery);

        queryBuilder.select("*").from(hasMany.table()).where(new Where(hasMany.key1(), tId));

        List<Integer> ids = new ArrayList<>();

        ResultSet set = queryBuilder.execute();
        while (set.next()) {
            ids.add(set.getInt(hasMany.key2()));
        }
        queryBuilder.close();

        return ids;
    }

    public int getReferenceId(Object o) {
        Field id = this.getId(o.getClass());
        if (id == null) {
            throw new RuntimeException("Class %s is not annotated with @Id".formatted(o.getClass().getName()));
        }

        return (int) Reflect.on(o).get(id.getName());
    }
    
    private String toSnakeCase(String camel) {
        return camel.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT);
    }

    /* Anotation processor */

    public String getTable() {
        if (!this.isEntity(this.getClazz())) {
            throw new RuntimeException("Class %s is not annotated with @Entity".formatted(this.getClazz().getName()));
        }

        Entity entity = this.getEntity(this.getClazz());
        if (entity.value().isBlank() || entity.value().isEmpty()) {
            return this.getClazz().getSimpleName();
        }

        return entity.value();
    }

    private Entity getEntity(Class<?> clazz) {
        Entity entity = clazz.isAnnotationPresent(Entity.class) ? clazz.getAnnotation(Entity.class) : null;

        if (entity == null && clazz.getSuperclass() != null) {
            entity = this.getEntity(clazz.getSuperclass());
        }

        if (entity == null) {
            for (Class<?> i : clazz.getInterfaces()) {
                entity = this.getEntity(i);
                if (entity != null) break;
            }
        }

        return entity;
    }

    private boolean isEntity(Class<?> clazz) {
        return this.getEntity(clazz) != null;
    }

    public List<Field> getProperties() {
        return this.getProperties(this.getClazz());
    }

    public List<Field> getProperties(Class<?> clazz) {
        return this.getAnnotated(clazz, Property.class);
    }

    public List<Field> getBelongs() {
        return this.getBelongs(this.getClazz());
    }

    public List<Field> getBelongs(Class<?> clazz) {
        return this.getAnnotated(clazz, BelongsTo.class);
    }

    public List<Field> getHasMany() {
        return this.getHasMany(this.getClazz());
    }

    public List<Field> getHasMany(Class<?> clazz) {
        return this.getAnnotated(clazz, HasMany.class);
    }

    public List<Field> getAnnotated(Class<? extends Annotation> annotation) {
        return this.getAnnotated(this.getClazz(), annotation);
    }

    public Field getId() {
        return this.getId(this.getClazz());
    }

    public List<Field> getAnnotated(Class<?> clazz, Class<? extends Annotation> annotation) {
        List<Field> fields = Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.isAnnotationPresent(annotation)).collect(Collectors.toList());

        if (clazz.getSuperclass() != null) {
            fields.addAll(this.getAnnotated(clazz.getSuperclass(), annotation));
        }

        for (Class<?> i : clazz.getInterfaces()) {
            fields.addAll(this.getAnnotated(i, annotation));
        }

        return fields;
    }

    public Field getId(Class<?> clazz) {
        Field field = Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.isAnnotationPresent(Id.class)).findFirst().orElse(null);

        if (field == null && clazz.getSuperclass() != null) {
            field = this.getId(clazz.getSuperclass());
        }

        if (field == null) {
            for (Class<?> i : clazz.getInterfaces()) {
                field = this.getId(i);
            }
        }

        return field;
    }

}
