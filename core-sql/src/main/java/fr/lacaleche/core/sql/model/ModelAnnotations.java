package fr.lacaleche.core.sql.model;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Id;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/** What the annotations of a model say, its parents and its interfaces included. */
public final class ModelAnnotations {

    private ModelAnnotations() {
    }

    public static Entity entity(Class<?> model) {
        Entity entity = ModelAnnotations.find(model);
        if (entity == null)
            throw new IllegalArgumentException("%s has no table: write @Entity(\"its_table\") on it".formatted(model.getName()));
        return entity;
    }

    public static String table(Class<?> model) {
        return ModelAnnotations.entity(model).value();
    }

    /** The class's own fields first, then those of its parents. */
    public static List<Field> fields(Class<?> model, Class<? extends Annotation> annotation) {
        List<Field> fields = new ArrayList<>();
        for (Class<?> type = model; type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields())
                if (field.isAnnotationPresent(annotation)) fields.add(field);
        }
        return fields;
    }

    public static Field idField(Class<?> model) {
        List<Field> fields = ModelAnnotations.fields(model, Id.class);
        if (fields.isEmpty()) throw new IllegalArgumentException("%s has no @Id: a model extends SqlModel".formatted(model.getName()));
        return fields.getFirst();
    }

    public static String idColumn(Class<?> model) {
        Field field = ModelAnnotations.idField(model);
        return ModelAnnotations.columnOf(field, field.getAnnotation(Id.class).column());
    }

    /** @param declared the column its annotation gives, blank or {@code "."} for the field's name */
    public static String columnOf(Field field, String declared) {
        return declared.isBlank() || declared.equals(".") ? field.getName() : declared;
    }

    private static Entity find(Class<?> type) {
        if (type == null) return null;

        Entity entity = type.getAnnotation(Entity.class);
        if (entity == null) entity = ModelAnnotations.find(type.getSuperclass());
        for (Class<?> parent : type.getInterfaces())
            if (entity == null) entity = ModelAnnotations.find(parent);
        return entity;
    }
}
