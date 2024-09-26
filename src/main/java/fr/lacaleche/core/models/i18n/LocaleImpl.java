package fr.lacaleche.core.models.i18n;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.HasMany;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.models.i18n.builder.TranslationBuilder;
import fr.lacaleche.core.models.i18n.builder.TranslationBuilderImpl;
import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.models.i18n.interfaces.Translation;

import java.util.List;

public abstract class LocaleImpl<C extends TranslationBuilder> extends SqlModel implements Locale<C> {

    @Property
    private String slug;

    @Property
    private boolean isDefault;

    @HasMany(clazz = TranslationImpl.class, field = "locale")
    private List<TranslationImpl> translations;

    @Override
    public String getSlug() {
        return slug;
    }

    @Override
    public boolean isDefault() {
        return isDefault;
    }

    @Override
    public List<TranslationImpl> getTranslations() {
        return translations;
    }

    @Override
    public boolean isTranslated(String key) {
        return translations.stream().anyMatch(t -> t.getKey().getKey().equals(key));
    }

    @Override
    public Translation getTranslation(String key) {
        TranslationImpl translation = translations.stream().filter(t -> t.getKey().getKey().equals(key)).findFirst().orElse(null);
        if (translation != null) return translation;

        return new TranslationImpl(key);
    }

    @Override
    public C translate(String key) {
        return this.translate(this.getTranslation(key));
    }

    @Override
    public C t(String key) {
        return this.translate(key);
    }

    @Override
    public C t(Translation translation) {
        return this.translate(translation);
    }

    @Override
    public C ct(String trueKey, String falseKey, boolean condition) {
        return condition ? this.t(trueKey) : this.t(falseKey);
    }

    @Override
    public C ct(Translation trueTranslation, Translation falseTranslation, boolean condition) {
        return condition ? this.t(trueTranslation) : this.t(falseTranslation);
    }

    @Override
    public String toString() {
        return "LocaleImpl { slug='%s', default='%b' }".formatted(slug, isDefault);
    }

}
