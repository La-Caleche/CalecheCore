package fr.lacaleche.core.sql.model.annotation;

import fr.lacaleche.core.sql.model.SqlModel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The one model that points at this one. Read only: writing this model does not write it. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface HasOne {

    Class<? extends SqlModel> clazz();

    /** The table that joins the two, when its own table has no column for it. */
    String table() default "";

    /** The column that holds the id of this model, in the joining table when there is one, in the other's otherwise. */
    String field();

    /** The column of the joining table that holds the other's id. */
    String targetField() default "id";
}
