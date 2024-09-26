package fr.lacaleche.core.models.i18n.builder;

public interface TranslationBuilder<C extends TranslationBuilder<C>> {

    C arg(String key, String value);

    C arg(String key, int value);

    C arg(String key, double value);

    C arg(String key, boolean value);

    C arg(String key, long value);

    C arg(String key, float value);

    C arg(String key, short value);

    C arg(String key, byte value);

    C arg(String key, char value);

    C arg(TArg argument);

    <R> C ph(String key, R r);

    <R, S> C ph(String key, R r, S s);

    <R, S, T> C ph(String key, R r, S s, T t);

    <R, S, T, U> C ph(String key, R r, S s, T t, U u);

    C from(String from);

    String build();

}
