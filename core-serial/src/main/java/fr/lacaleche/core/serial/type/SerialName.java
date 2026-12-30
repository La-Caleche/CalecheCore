package fr.lacaleche.core.serial.type;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * The name a record has in a text. Core 2 finds its own class by this name, so it is the name of the class there,
 * package included, wherever the record lives here.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface SerialName {

    String value();

    /** Core 2 writes the name of a class marked {@code as} before the strategy, and after it for the others. */
    boolean first() default false;
}
