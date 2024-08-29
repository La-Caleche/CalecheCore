package fr.lacaleche.core.databases.mysql.models.annotations;

import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.ClassMatcher;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface BelongsTo {

    String column() default ".";

    Class<? extends ClassMatcher> classMatcher() default ClassMatcher.class;

}
