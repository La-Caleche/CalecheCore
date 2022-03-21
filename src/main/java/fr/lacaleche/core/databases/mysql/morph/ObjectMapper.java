package fr.lacaleche.core.databases.mysql.morph;

import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.annotations.Reference;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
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

    public T map(ResultSet rs) {
        Objenesis objenesis = new ObjenesisStd();
        T t = (T) objenesis.newInstance(this.getClazz());
        Reflect reflect = Reflect.on(t);

        try {
            Field idField = this.getId(this.getClazz());
            Id idAnnotation = idField.getAnnotation(Id.class);
            int id = rs.getInt(idAnnotation.column().isBlank() || idAnnotation.column().equals(".") ? "id" : idAnnotation.column());

            if (idField != null) {
                reflect.set(idField.getName(), id);
            }
        } catch (Exception e) {
            Logger.err("Error while mapping id");
            SentryAPIImpl.getInstance().captureException(e);
        }

        this.getProperties().stream().forEach(f -> {
            Property property = f.getAnnotation(Property.class);
            String columnName = property.column().isBlank() || property.column().equals(".") ? f.getName() : property.column();
            try {
                reflect.set(f.getName(), rs.getObject(columnName.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT)));
            } catch (Exception e) {
                Logger.err("Error while mapping %s".formatted(columnName));
                SentryAPIImpl.getInstance().captureException(e);
            }
        });

        this.getReferences().stream().forEach(f -> {
            Reference reference = f.getAnnotation(Reference.class);
            String columnName = reference.column().isBlank() || reference.column().equals(".") ? f.getName() : reference.column();
            try {
                int id = rs.getInt(columnName.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT));

                if (id != 0) {
                    SqlModel ref = new ModelFilter<SqlModel>()
                            .findWithSql(
                                    (Class<SqlModel>) f.getType(),
                                    c -> c.getId() == id,
                                    (queryBuilder) -> queryBuilder.where(new Where("id", id))
                            );
                    if (ref != null) {
                        reflect.set(f.getName(), ref);
                    } else {
                        Logger.warn("Unable to find ref %s with id %d for %s".formatted(columnName, id, t.getClass().getName()));
                    }
                }
            } catch (Exception e) {
                Logger.err("Error while mapping %s".formatted(columnName));
                SentryAPIImpl.getInstance().captureException(e);
            }
        });

        return t;
    }

    public int getReferenceId(Object o) {
        Field id = this.getId(o.getClass());
        if (id == null) {
            throw new RuntimeException("Class %s is not annotated with @Id".formatted(o.getClass().getName()));
        }

        return (int) Reflect.on(o).get(id.getName());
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

        if (entity == null && clazz.getInterfaces() != null) {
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

    public List<Field> getReferences() {
        return this.getReferences(this.getClazz());
    }

    public List<Field> getReferences(Class<?> clazz) {
        return this.getAnnotated(clazz, Reference.class);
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

        if (clazz.getInterfaces() != null) {
            for (Class<?> i : clazz.getInterfaces()) {
                fields.addAll(this.getAnnotated(i, annotation));
            }
        }

        return fields;
    }

    public Field getId(Class<?> clazz) {
        Field field = Arrays.stream(clazz.getDeclaredFields()).filter(f -> f.isAnnotationPresent(Id.class)).findFirst().orElse(null);

        if (field == null && clazz.getSuperclass() != null) {
            field = this.getId(clazz.getSuperclass());
        }

        if (field == null && clazz.getInterfaces() != null) {
            for (Class<?> i : clazz.getInterfaces()) {
                field = this.getId(i);
            }
        }

        return field;
    }

}
