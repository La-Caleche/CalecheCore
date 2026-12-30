package fr.lacaleche.core.sql.model.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** The table of a model. On its class, one it extends, or an interface it implements. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Entity {

    /** The table's name. */
    String value();

    /** {@code delete()} does nothing. */
    boolean deleteLocked() default false;

    /** {@code save()} does nothing. */
    boolean updateLocked() default false;

    /** Its changes are not written in the table {@code logs}. */
    boolean logLocked() default false;
}
