package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.SqlModel;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.stream.Collectors;

/** What Morph put in the fields of a model. Models it holds are shown by their number only. */
public final class Shown {

    private Shown() {
    }

    public static String of(SqlModel model) {
        if (model == null) return "nothing";

        StringBuilder text = new StringBuilder(Shown.number(model));
        for (Class<?> type = model.getClass(); type != TracedModel.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) continue;
                text.append(", ").append(field.getName()).append('=').append(Shown.value(Shown.read(field, model)));
            }
        }
        return text.append(", createdAt=").append(model.getCreatedAt()).append(", updatedAt=").append(model.getUpdatedAt()).toString();
    }

    /** Sorted: Morph gives models in no order. */
    public static String of(Collection<? extends SqlModel> models) {
        return models.stream().map(Shown::number).sorted().collect(Collectors.joining(", ", "[", "]"));
    }

    @SuppressWarnings("unchecked") // The lists of the models of the tests hold models.
    private static String value(Object value) {
        if (value instanceof SqlModel model) return Shown.number(model);
        if (value instanceof Collection<?> models) return Shown.of((Collection<SqlModel>) models);
        return String.valueOf(value);
    }

    private static String number(SqlModel model) {
        return model.getClass().getSimpleName() + " #" + model.getId();
    }

    private static Object read(Field field, SqlModel model) {
        try {
            field.setAccessible(true);
            return field.get(model);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
