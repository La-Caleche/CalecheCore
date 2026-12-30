package fr.lacaleche.core.sql.model.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** A model this one points at, by a column that holds its id. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface BelongsTo {

    /** The field's name when it is not given. Written in snake case: {@code ownerId} is {@code owner_id}. */
    String column() default ".";
}
