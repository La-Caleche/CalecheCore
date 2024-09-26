package fr.lacaleche.core.models.i18n.builder;

import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.models.i18n.interfaces.Translation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class TranslationBuilderImpl<C extends TranslationBuilder<C>> implements TranslationBuilder<C> {

    protected final Translation translation;
    protected final List<TArg> arguments;
    protected final Map<String, List<?>> placeholders;
    protected final Locale<C> locale;

    protected String from;

    public TranslationBuilderImpl(Translation translation, Locale<C> locale) {
        this.translation = translation;
        this.arguments = new ArrayList<>();
        this.placeholders = new HashMap<>();
        this.from = null;
        this.locale = locale;
    }

    @SuppressWarnings("unchecked")
    protected C self() {
        return (C) this;
    }

    @Override
    public C arg(String key, String value) {
        return this.arg(new TArg(key, value));
    }

    @Override
    public C arg(String key, int value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(String key, double value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(String key, boolean value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(String key, long value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(String key, float value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(String key, short value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(String key, byte value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(String key, char value) {
        return this.arg(key, String.valueOf(value));
    }

    @Override
    public C arg(TArg argument) {
        this.arguments.add(argument);
        return self();
    }

    @Override
    public <R> C ph(String key, R r) {
        this.placeholders.put(key, List.of(r));
        return self();
    }

    @Override
    public <R, S> C ph(String key, R r, S s) {
        this.placeholders.put(key, List.of(r, s));
        return self();
    }

    @Override
    public <R, S, T> C ph(String key, R r, S s, T t) {
        this.placeholders.put(key, List.of(r, s, t));
        return self();
    }

    @Override
    public <R, S, T, U> C ph(String key, R r, S s, T t, U u) {
        this.placeholders.put(key, List.of(r, s, t, u));
        return self();
    }

    @Override
    public C from(String from) {
        this.from = from;
        return self();
    }

    @Override
    public String build() {
        String translation = this.translation.getTranslation();
        for (TArg argument : this.arguments) {
            translation = translation.replace("#{" + argument.getKey() + "}", argument.getValue());
        }
        return translation;
    }

}
