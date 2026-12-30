package fr.lacaleche.core.serial.type;

import fr.lacaleche.core.serial.SerialException;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Set;

/** What each record looks like, found once. */
public final class SerialTypeCache {

    private final ClassValue<SerialType> types = new ClassValue<>() {
        @Override
        protected SerialType computeValue(Class<?> type) {
            return new SerialType(type);
        }
    };

    /** @throws SerialException when the record holds what a text cannot, with every mistake */
    public SerialType of(Class<?> type) {
        return this.types.get(type);
    }

    /** @throws SerialException when the type, or a record it leads to, could never be written */
    public void check(Type type) {
        this.check(type, new HashSet<>());
    }

    /** @param seen a record can hold itself: it is looked at once */
    private void check(Type type, Set<Type> seen) {
        if (!seen.add(type)) return;

        if (type instanceof Class<?> simple && simple.isRecord()) {
            this.of(simple).fields().forEach(field -> this.check(field.type(), seen));
            return;
        }
        if (!SerialType.isKnown(type)) throw new SerialException("%s cannot be written. %s".formatted(type.getTypeName(), SerialType.WHAT_TO_USE));

        if (type instanceof ParameterizedType generic) {
            for (Type argument : generic.getActualTypeArguments()) {
                this.check(argument, seen);
            }
        }
    }
}
