package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.Database;
import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.BelongsTo;
import fr.lacaleche.core.sql.model.annotation.HasMany;
import fr.lacaleche.core.sql.model.annotation.Property;
import fr.lacaleche.core.sql.morph.builder.Where;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class HasManyParser extends AbstractParser {

    private static final Logger LOGGER = LoggerFactory.getLogger(HasManyParser.class);

    @Override
    public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) throws SQLException {
        for (Field field : ModelAnnotations.fields(query.getClazz(), HasMany.class)) {
            if (!field.getType().isAssignableFrom(List.class)) {
                LOGGER.warn("The field {} of {} is not read: @HasMany fills a List, not a {}",
                        field.getName(), query.getClazz().getSimpleName(), field.getType().getSimpleName());
                continue;
            }

            HasMany many = field.getAnnotation(HasMany.class);
            List<SqlModel> found = many.table().isEmpty()
                    ? this.pointingAt(model.getId(), many, query.database())
                    : this.joinedWith(model.getId(), many, query.database());
            this.setValue(Reflect.on(model), field.getName(), found);
        }
    }

    private List<SqlModel> pointingAt(int id, HasMany many, Database database) {
        return database.<SqlModel>filter(many.clazz())
                .cache(cached -> this.pointsAt(id, cached, many.field()))
                .sql(sql -> sql.where(new Where(many.field(), id)))
                .getAll()
                .collect(Collectors.toList());
    }

    private List<SqlModel> joinedWith(int id, HasMany many, Database database) throws SQLException {
        List<Integer> ids = new JoinTable(many.table(), many.field(), many.targetField()).idsFor(id, database.datastore());
        if (ids.isEmpty()) return new ArrayList<>();

        this.cacheOwners(many.clazz(), ids, database);
        return database.<SqlModel>filter(many.clazz())
                .cache(cached -> ids.contains(cached.getId()))
                .sql(sql -> sql.where(new Where.In(ModelAnnotations.idColumn(many.clazz()), ids)))
                .getAll()
                .collect(Collectors.toList());
    }

    /**
     * Kept from Core 2. For each {@code @BelongsTo} of the joined models, looks for their ids in the owner's own table, by
     * the column of the annotation. What it finds is not used here, and only goes in the cache. When the owner's table has
     * no such column, the whole read fails.
     */
    private void cacheOwners(Class<? extends SqlModel> model, List<Integer> ids, Database database) {
        for (Field field : ModelAnnotations.fields(model, BelongsTo.class)) {
            LOGGER.debug("{} belongs to a {}", model.getName(), field.getType().getSimpleName());
            database.<SqlModel>filter(field.getType().asSubclass(SqlModel.class))
                    .sql(sql -> sql.where(new Where.In(field.getAnnotation(BelongsTo.class).column(), ids)))
                    .getAll();
        }
    }

    /** @param name a field of the model, or the column of one */
    private boolean pointsAt(int id, SqlModel model, String name) {
        Reflect reflect = Reflect.on(model);
        String field = reflect.fields().containsKey(name) ? name : this.fieldOf(model.getClass(), name);
        if (field == null) return false;

        return switch (reflect.<Object>get(field)) {
            case Integer other -> other == id;
            case SqlModel other -> other.getId() == id;
            case String other -> Integer.parseInt(other) == id;
            case null, default -> false;
        };
    }

    /**
     * Kept from Core 2: when the class has a {@code @BelongsTo}, the columns of its {@code @Property} are not looked at. A
     * {@code @HasMany} that names one of them, when the field itself has another name, finds nothing: its list is empty.
     *
     * @return null when no field has this column
     */
    private String fieldOf(Class<?> model, String column) {
        List<Field> owners = ModelAnnotations.fields(model, BelongsTo.class);
        for (Field field : owners)
            if (field.getAnnotation(BelongsTo.class).column().equals(column)) return field.getName();
        if (!owners.isEmpty()) return null;

        for (Field field : ModelAnnotations.fields(model, Property.class))
            if (field.getAnnotation(Property.class).column().equals(column)) return field.getName();
        return null;
    }
}
