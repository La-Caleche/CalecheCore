package fr.lacaleche.core.commands;

import fr.lacaleche.core.commands.interfaces.ArgumentsCommandManager;
import fr.lacaleche.core.commands.parsers.typed.CoreDoubleParser;
import fr.lacaleche.core.commands.parsers.typed.CoreFloatParser;
import org.incendo.cloud.parser.standard.*;
import org.incendo.cloud.suggestion.BlockingSuggestionProvider;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public class ArgumentsCommandManagerImpl<C> implements ArgumentsCommandManager<C> {

    private final Map<Class<?>, BiFunction<Class<?>, String, ?>> parsers;
    private final Map<Class<?>, Function<Class<?>, BlockingSuggestionProvider.Strings<C>>> suggestions;

    private void initParsers() {
        this.parsers.put(Boolean.class, (c, s) -> Boolean.valueOf(s));
        this.parsers.put(Byte.class, (c, s) -> Byte.valueOf(s));
        this.parsers.put(Short.class, (c, s) -> Short.valueOf(s));
        this.parsers.put(Integer.class, (c, s) -> Integer.valueOf(s));
        this.parsers.put(Long.class, (c, s) -> Long.valueOf(s));
        this.parsers.put(Float.class, (c, s) -> Float.valueOf(s));
        this.parsers.put(Double.class, (c, s) -> Double.valueOf(s));
        this.parsers.put(Character.class, (c, s) -> s.charAt(0));
        this.parsers.put(Enum.class, (c, s) -> Enum.valueOf((Class<Enum>) c, s.toUpperCase(Locale.ROOT)));
        this.parsers.put(String.class, (c, s) -> s);
    }

    private void initSuggestions() {
        this.suggestions.put(Boolean.class, (clazz) -> new BooleanParser<>(false));
        this.suggestions.put(Byte.class, (clazz) -> new ByteParser<>((byte) -128, (byte) 127));
        this.suggestions.put(Short.class, (clazz) -> new ShortParser<>(Short.MIN_VALUE, (short) 32_767));
        this.suggestions.put(Integer.class, (clazz) -> new IntegerParser<>(Integer.MIN_VALUE, Integer.MAX_VALUE));
        this.suggestions.put(Long.class, (clazz) -> new LongParser<>(Long.MIN_VALUE, Long.MAX_VALUE));
        this.suggestions.put(Float.class, (clazz) -> new CoreFloatParser<>());
        this.suggestions.put(Double.class, (clazz) -> new CoreDoubleParser<>());
        this.suggestions.put(Enum.class, (clazz) -> new EnumParser(clazz));
    }

    public ArgumentsCommandManagerImpl() {
        this.parsers = new HashMap<>();
        this.suggestions = new HashMap<>();

        this.initParsers();
        this.initSuggestions();
    }

    @Override
    public BiFunction<Class<?>, String, ?> getArgumentParser(Class<?> type) {
        BiFunction<Class<?>, String, ?> parser = this.parsers.get(type);
        if (parser == null) {
            if (type == Object.class) return null;
            parser = this.getArgumentParser(type.getSuperclass());
        }
        return parser;
    }

    @Override
    public Function<Class<?>, BlockingSuggestionProvider.Strings<C>> getSuggestionProvider(Class<?> type) {
        Function<Class<?>, BlockingSuggestionProvider.Strings<C>> function = this.suggestions.get(type);
        if (function == null) {
            if (type == Object.class) return null;
            function = this.getSuggestionProvider(type.getSuperclass());
        }
        return function;
    }

}
