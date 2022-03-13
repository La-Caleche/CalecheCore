package fr.lacaleche.core.databases.mysql.morph;

import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.stream.Stream;

public class ObjectMapper<T> {

    private Query<T> query;

    public ObjectMapper(Query<T> query) {
        this.query = query;
    }

    private Class<T> getClazz() {
        return query.getClazz();
    }

    public String getTable() {
        if (!this.isEntity()) {
            throw new RuntimeException("Class %s is not annotated with @Entity".formatted(this.getClazz().getName()));
        }

        Entity entity = this.getClazz().getAnnotation(Entity.class);
        if (entity.value().isBlank() || entity.value().isEmpty()) {
            return this.getClazz().getSimpleName();
        }

        return entity.value();
    }

    public String getId() {
        if (!this.isEntity()) {
            throw new RuntimeException("Class %s is not annotated with @Entity".formatted(this.getClazz().getName()));
        }

        Field field = Arrays.stream(this.getClazz().getFields()).filter(f -> f.isAnnotationPresent(Id.class)).findFirst().orElse(null);
        if (field == null) {
            throw new RuntimeException("Class %s has no field annoted with @Id".formatted(this.getClazz().getName()));
        }

        return field.getName();
    }

    public Stream<Field> getProperties() {
        return Arrays.stream(this.getClazz().getFields()).filter(f -> f.isAnnotationPresent(Property.class));
    }

    private boolean isEntity() {
        return this.getClazz().isAnnotationPresent(Entity.class);
    }

}
