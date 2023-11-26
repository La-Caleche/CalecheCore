package fr.lacaleche.core.utils.seripet.annotations;

import fr.lacaleche.core.utils.seripet.None;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Serializer {
    String[] variables() default {};

    Class<?> as() default None.class;
}