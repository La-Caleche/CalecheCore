package fr.lacaleche.core.listener;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks an annotation that gives a method something to hear. A listener has one kind of them only: whoever reads one kind
 * would leave the methods of another without a word.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.ANNOTATION_TYPE)
public @interface HandlerAnnotation {
}
