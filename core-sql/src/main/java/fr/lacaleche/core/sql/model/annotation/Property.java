package fr.lacaleche.core.sql.model.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** A field held by a column. Its class is the one the MySQL driver gives, or LocalDateTime for a {@code TIMESTAMP}. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Property {

    /** The field's name when it is not given. Written in snake case: {@code endAt} is {@code end_at}. */
    String column() default ".";
}
