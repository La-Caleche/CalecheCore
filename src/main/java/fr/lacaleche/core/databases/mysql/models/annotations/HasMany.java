package fr.lacaleche.core.databases.mysql.models.annotations;

import fr.lacaleche.core.databases.mysql.models.SqlModel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface HasMany {

    Class<? extends SqlModel> clazz();

    String table() default "";

    String field();

    String targetField() default "id";

}
