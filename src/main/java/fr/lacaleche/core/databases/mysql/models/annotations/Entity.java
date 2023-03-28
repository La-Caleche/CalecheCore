package fr.lacaleche.core.databases.mysql.models.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Entity {

    /**
     * @return the collection name to for this entity.  Defaults to the class's simple name
     * @see Class#getSimpleName()
     */
    String value() default ".";

    boolean deleteLocked() default false;

    boolean updateLocked() default false;

    boolean logLocked() default false;

}
