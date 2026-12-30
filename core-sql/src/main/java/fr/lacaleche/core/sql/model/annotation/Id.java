package fr.lacaleche.core.sql.model.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The primary key. {@link fr.lacaleche.core.sql.model.SqlModel} has one already, the column {@code id}. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Id {

    /** The field's name when it is not given. Written as it is. */
    String column() default ".";

    Type type() default Type.AUTO_INCREMENT;

    enum Type {
        AUTO_INCREMENT,
        UUID,
        CUSTOM
    }
}
