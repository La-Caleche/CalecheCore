package fr.lacaleche.core.sql.model.annotation;

import fr.lacaleche.core.sql.model.SqlModel;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The models that point at this one, in a {@code List}. Read only: writing this model does not write them. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface HasMany {

    Class<? extends SqlModel> clazz();

    /** The table that joins the two, when their own table has no column for it. */
    String table() default "";

    /** The column that holds the id of this model, in the joining table when there is one, in theirs otherwise. */
    String field();

    /** The column of the joining table that holds their id. */
    String targetField() default "id";
}
