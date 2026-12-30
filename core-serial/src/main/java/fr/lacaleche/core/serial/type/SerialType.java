package fr.lacaleche.core.serial.type;

import fr.lacaleche.core.serial.SerialException;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** What a record looks like in a text: its name, and its components in their order. */
public final class SerialType {

    static final String WHAT_TO_USE = "Use a text, an int, a long, a double, a boolean, a UUID, an enum, a record with @SerialName,"
            + " a List of these, or a Map<String, Integer>";

    private static final Set<Class<?>> SIMPLE = Set.of(
            String.class, UUID.class,
            int.class, Integer.class, long.class, Long.class,
            double.class, Double.class, boolean.class, Boolean.class);

    private final Class<?> type;
    private final SerialName name;
    private final List<Field> fields;
    private final Constructor<?> constructor;

    /**
     * Looks at this record only: the ones it holds have their own.
     *
     * @throws SerialException when the record holds what a text cannot, with every mistake
     */
    public SerialType(Class<?> type) {
        this.type = type;
        this.name = type.getAnnotation(SerialName.class);
        if (!type.isRecord() || this.name == null)
            throw new SerialException("%s cannot be written: make it a record with @SerialName(\"its name in Core 2\")".formatted(type.getName()));

        List<String> mistakes = new ArrayList<>();
        this.fields = new ArrayList<>();
        for (RecordComponent component : type.getRecordComponents()) {
            if (!isKnown(component.getGenericType()))
                mistakes.add("%s is a %s".formatted(component.getName(), component.getGenericType().getTypeName()));
            component.getAccessor().setAccessible(true);
            this.fields.add(new Field(component.getName(), component.getGenericType(), component.getAccessor()));
        }
        if (!mistakes.isEmpty())
            throw new SerialException("%s cannot be written: %s. %s".formatted(type.getName(), String.join(", ", mistakes), WHAT_TO_USE));

        this.constructor = canonicalConstructor(type);
    }

    public String name() {
        return this.name.value();
    }

    /** @see SerialName#first() */
    public boolean isNameFirst() {
        return this.name.first();
    }

    public List<Field> fields() {
        return this.fields;
    }

    /** @param values one for each field, in their order */
    public Object create(Object... values) {
        try {
            return this.constructor.newInstance(values);
        } catch (InvocationTargetException exception) {
            throw new SerialException("%s refuses what was read: %s".formatted(this.type.getSimpleName(), exception.getCause().getMessage()),
                    exception.getCause());
        } catch (ReflectiveOperationException exception) {
            throw new SerialException("Unable to make a %s".formatted(this.type.getName()), exception);
        }
    }

    /**
     * A map of anything known is let through, though Core 2 only carries whole numbers in one: some of its packets declare
     * a map of texts that stays empty. The writer refuses it once it holds something.
     */
    static boolean isKnown(Type type) {
        if (type instanceof ParameterizedType generic) {
            Type[] arguments = generic.getActualTypeArguments();
            if (generic.getRawType() == List.class)
                return isKnown(arguments[0]) && !(arguments[0] instanceof ParameterizedType);
            return generic.getRawType() == Map.class && arguments[0] == String.class && isKnown(arguments[1]);
        }
        return type instanceof Class<?> simple
                && (SIMPLE.contains(simple) || simple.isEnum() || simple.isRecord() && simple.isAnnotationPresent(SerialName.class));
    }

    private static Constructor<?> canonicalConstructor(Class<?> type) {
        Class<?>[] parameters = Arrays.stream(type.getRecordComponents()).map(RecordComponent::getType).toArray(Class<?>[]::new);
        try {
            Constructor<?> constructor = type.getDeclaredConstructor(parameters);
            constructor.setAccessible(true);
            return constructor;
        } catch (NoSuchMethodException exception) {
            throw new SerialException("No canonical constructor in %s".formatted(type.getName()), exception);
        }
    }

    /** One component of the record. */
    public record Field(String name, Type type, Method accessor) {

        public Object of(Object owner) {
            try {
                return this.accessor.invoke(owner);
            } catch (ReflectiveOperationException exception) {
                throw new SerialException("Unable to read %s of a %s".formatted(this.name, owner.getClass().getName()), exception);
            }
        }
    }
}
