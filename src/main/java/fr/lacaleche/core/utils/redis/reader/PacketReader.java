package fr.lacaleche.core.utils.redis.reader;

import fr.lacaleche.core.events.enums.EventPriority;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface PacketReader {
    
    /**
     * Define the priority of the event.
     *
     * First priority to the last priority executed:
     *
     * - LOWEST
     * - LOW
     * - NORMAL
     * - HIGH
     * - HIGHEST
     * - MONITOR
     *
     * @since 1.0.0
     *
     * @return the priority
     */
    EventPriority priority() default EventPriority.NORMAL;
    
    /**
     * Define the state of the event.
     *
     * By default the executor is enabled.
     *
     * @since 1.0.0
     *
     * @return true or false depend if enabled or not
     * */
    boolean enabled() default true;
    
    /**
     * TODO
     * */
    Class<? extends PacketImpl> packet();
    
}
