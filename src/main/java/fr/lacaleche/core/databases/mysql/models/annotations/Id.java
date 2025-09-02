package fr.lacaleche.core.databases.mysql.models.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface Id {

    String column() default ".";

    Type type() default Type.AUTO_INCREMENT;

    enum Type {
        AUTO_INCREMENT,
        UUID,
        CUSTOM
    }

}
