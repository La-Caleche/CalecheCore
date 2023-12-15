package fr.lacaleche.core.databases.mysql.morph.parser;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.Parser;
import fr.lacaleche.core.databases.mysql.morph.parser.strategy.interfaces.SqlStrategy;
import fr.lacaleche.core.utils.logger.Logger;
import org.joor.Reflect;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public abstract class AbstractParser<T> implements Parser<T> {

    private Query<T> query;
    private Object parent;

    public AbstractParser(Query<T> query, Object parent) {
        this.query = query;
        this.parent = parent;
    }

    @Override
    public Class<T> getClazz() {
        return query.getClazz();
    }

    @Override
    public Query<T> getQuery() {
        return query;
    }

    @Override
    public Object getParent() {
        return parent;
    }

    @Override
    public List<Field> getAnnotatedFields(Class<? extends Annotation> annotation) {
        return this.getAnnotatedFields(this.getClazz(), annotation);
    }

    @Override
    public List<Field> getAnnotatedFields(Class<?> clazz, Class<? extends Annotation> annotation) {
        List<Field> fields = Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.isAnnotationPresent(annotation)).collect(Collectors.toList());

        if (clazz.getSuperclass() != null) {
            fields.addAll(this.getAnnotatedFields(clazz.getSuperclass(), annotation));
        }

        for (Class<?> i : clazz.getInterfaces()) {
            fields.addAll(this.getAnnotatedFields(i, annotation));
        }

        return fields;
    }

    @Override
    public Field getIdField() {
        return this.getIdField(this.getClazz());
    }

    @Override
    public Field getIdField(Class<?> clazz) {
        Field field = Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.isAnnotationPresent(Id.class)).findFirst().orElse(null);

        if (field == null && clazz.getSuperclass() != null) {
            field = this.getIdField(clazz.getSuperclass());
        }

        if (field == null) {
            for (Class<?> i : clazz.getInterfaces()) {
                field = this.getIdField(i);
            }
        }

        return field;
    }

    @Override
    public String getTable() {
        return this.getTable(this.getClazz());
    }

    @Override
    public String getTable(Class<?> clazz) {
        if (!this.isEntity(clazz)) {
            throw new RuntimeException("Class %s is not annotated with @Entity".formatted(clazz.getName()));
        }

        Entity entity = this.getEntity(clazz);
        if (entity.value().isBlank() || entity.value().isEmpty()) {
            return clazz.getSimpleName();
        }

        return entity.value();
    }

    @Override
    public int getReferenceId(Object o) {
        Field id = this.getIdField(o.getClass());
        if (id == null) {
            throw new RuntimeException("Class %s is not annotated with @Id".formatted(o.getClass().getName()));
        }

        return Reflect.on(o).get(id.getName());
    }

    @Override
    public void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) throws SQLException {}

    @Override
    public void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder) {}

    @Override
    public void setValue(Reflect reflect, String name, Object value) {
        if (value == null) return;
        Map<String, Object> cachedValues = reflect.get("cachedValues");

        SqlStrategy<?, ?> strategy = getDatabase().getSqlStrategyFactory().getStrategies()
                .stream().filter(sqlStrategy -> sqlStrategy.supports(value.getClass())).findFirst()
                .orElse(getDatabase().getSqlStrategyFactory().getDefaultStrategy());

        if (cachedValues != null) {
            cachedValues.put(name, strategy.fromDatabase(value));
        }

        reflect.set(name, strategy.fromDatabase(value));
    }

    @Override
    public SqlDatabase getDatabase() {
        return Core.get().getDatabase();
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

    protected String toSnakeCase(String camel) {
        return camel.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT);
    }

}
