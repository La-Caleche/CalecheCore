package fr.lacaleche.core.option;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * How the values of an option are written as text, in a command and in the store.
 *
 * @param reader      throws an {@link IllegalArgumentException} that says what to write instead
 * @param suggestions what a command can propose, empty when anything goes
 */
public record OptionKind<T>(Function<String, T> reader, Function<T, String> writer, List<String> suggestions) {

    private static final int NAMES_IN_A_MESSAGE = 10;

    public static OptionKind<Boolean> flag() {
        return new OptionKind<>(OptionKind::readFlag, String::valueOf, List.of("true", "false"));
    }

    public static OptionKind<Integer> number() {
        return new OptionKind<>(text -> readNumber(text, Integer::valueOf), String::valueOf, List.of());
    }

    public static OptionKind<Long> longNumber() {
        return new OptionKind<>(text -> readNumber(text, Long::valueOf), String::valueOf, List.of());
    }

    public static OptionKind<String> text() {
        return new OptionKind<>(Function.identity(), Function.identity(), List.of());
    }

    public static <E extends Enum<E>> OptionKind<E> choice(Class<E> type) {
        List<String> names = Arrays.stream(type.getEnumConstants()).map(Enum::name).toList();
        return new OptionKind<>(text -> readChoice(text, type), Enum::name, names);
    }

    /** The tables hold 1 and 0, written by Core 2. */
    private static Boolean readFlag(String text) {
        if (text.equalsIgnoreCase("true") || text.equals("1")) return true;
        if (text.equalsIgnoreCase("false") || text.equals("0")) return false;

        throw new IllegalArgumentException("'%s' is neither true nor false".formatted(text));
    }

    private static <N extends Number> N readNumber(String text, Function<String, N> reader) {
        try {
            return reader.apply(text);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("'%s' is not a whole number, or is too large".formatted(text), exception);
        }
    }

    private static <E extends Enum<E>> E readChoice(String text, Class<E> type) {
        E[] constants = type.getEnumConstants();
        for (E constant : constants) {
            if (constant.name().equalsIgnoreCase(text)) return constant;
        }

        String names = Arrays.stream(constants).limit(NAMES_IN_A_MESSAGE).map(Enum::name).collect(Collectors.joining(", "));
        String more = constants.length > NAMES_IN_A_MESSAGE ? "..." : "";
        throw new IllegalArgumentException("'%s' is not one of %s%s".formatted(text, names, more));
    }
}
