package fr.lacaleche.core.redis.packet;

import fr.lacaleche.core.listener.HandlerAnnotation;
import fr.lacaleche.core.redis.Redis;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * A method that hears a packet, or answers a request, once its object is given to {@link Redis#add}:
 *
 * <pre>{@code
 * @PacketReader
 * void onMove(Received<WarpMoved> received) {
 * }
 *
 * @PacketReader
 * void onQuestion(Asked<WarpPlace, WhereIsWarp> asked) {
 * }
 * }</pre>
 *
 * <p>It returns nothing, need not be public, and never runs on the main thread: see {@link Redis}. When two methods of one
 * class take the same packet, their order is not promised.
 */
@HandlerAnnotation
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface PacketReader {
}
