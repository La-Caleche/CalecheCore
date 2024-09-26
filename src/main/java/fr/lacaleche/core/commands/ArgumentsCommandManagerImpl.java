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

    private final Map<Class<?>, BiFunction<Class<?>, String, ?>> PARSERS = new HashMap<>();
    private void initParsers() {
        PARSERS.put(Boolean.class, (c, s) -> Boolean.valueOf(s));
        PARSERS.put(Byte.class, (c, s) -> Byte.valueOf(s));
        PARSERS.put(Short.class, (c, s) -> Short.valueOf(s));
        PARSERS.put(Integer.class, (c, s) -> Integer.valueOf(s));
        PARSERS.put(Long.class, (c, s) -> Long.valueOf(s));
        PARSERS.put(Float.class, (c, s) -> Float.valueOf(s));
        PARSERS.put(Double.class, (c, s) -> Double.valueOf(s));
        PARSERS.put(Character.class, (c, s) -> s.charAt(0));
        PARSERS.put(Enum.class, (c, s) -> Enum.valueOf((Class<Enum>) c, s.toUpperCase(Locale.ROOT)));
        PARSERS.put(String.class, (c, s) -> s);
    }

    private final Map<Class<?>, Function<Class<?>, BlockingSuggestionProvider.Strings<C>>> SUGGESTIONS = new HashMap<>();
    private void initSuggestions() {
        SUGGESTIONS.put(Boolean.class, (clazz) -> new BooleanParser<>(false));
        SUGGESTIONS.put(Byte.class, (clazz) -> new ByteParser<>((byte) -128, (byte) 127));
        SUGGESTIONS.put(Short.class, (clazz) -> new ShortParser<>(Short.MIN_VALUE, (short) 32767));
        SUGGESTIONS.put(Integer.class, (clazz) -> new IntegerParser<>(Integer.MIN_VALUE, Integer.MAX_VALUE));
        SUGGESTIONS.put(Long.class, (clazz) -> new LongParser<>(Long.MIN_VALUE, Long.MAX_VALUE));
        SUGGESTIONS.put(Float.class, (clazz) -> new CoreFloatParser<>());
        SUGGESTIONS.put(Double.class, (clazz) -> new CoreDoubleParser<>());
        SUGGESTIONS.put(Enum.class, (clazz) -> new EnumParser(clazz));
    }

    public ArgumentsCommandManagerImpl() {
        this.initParsers();
        this.initSuggestions();
    }

    @Override
    public BiFunction<Class<?>, String, ?> getArgumentParser(Class<?> type) {
        BiFunction<Class<?>, String, ?> parser = PARSERS.get(type);
        if (parser == null) {
            if (type == Object.class) return null;
            parser = this.getArgumentParser(type.getSuperclass());
        }
        return parser;
    }

    @Override
    public Function<Class<?>, BlockingSuggestionProvider.Strings<C>> getSuggestionProvider(Class<?> type) {
        Function<Class<?>, BlockingSuggestionProvider.Strings<C>> function = SUGGESTIONS.get(type);
        if (function == null) {
            if (type == Object.class) return null;
            function = this.getSuggestionProvider(type.getSuperclass());
        }
        return function;
    }

}
