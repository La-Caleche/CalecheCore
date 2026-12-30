package fr.lacaleche.core.event;

import fr.lacaleche.core.listener.HandlerAnnotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * A method that hears the events of the class it takes, once its object is given to {@link Events#add}:
 *
 * <pre>{@code
 * @CoreEventHandler
 * void onJoin(PlayerJoined event) {
 * }
 * }</pre>
 *
 * <p>It returns nothing, and need not be public. Two methods of one class for the same event run in the order of their
 * priorities; with the same priority, their order is not promised.
 */
@HandlerAnnotation
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface CoreEventHandler {

    EventPriority priority() default EventPriority.NORMAL;
}
