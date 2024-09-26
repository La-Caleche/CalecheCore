package fr.lacaleche.core.models.i18n.interfaces;

import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.models.i18n.TranslationImpl;
import fr.lacaleche.core.models.i18n.builder.TranslationBuilder;

import java.util.List;

@Entity("locales")
public interface Locale<C extends TranslationBuilder> extends ISqlModel {

    String getSlug();

    boolean isDefault();

    List<TranslationImpl> getTranslations();

    boolean isTranslated(String key);

    Translation getTranslation(String key);

    C translate(String key);

    C translate(Translation translation);

    C t(String key);

    C t(Translation translation);

    C ct(String trueKey, String falseKey, boolean condition);

    C ct(Translation trueTranslation, Translation falseTranslation, boolean condition);

}
