package fr.lacaleche.core.events.utils;

import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.events.annotations.CoreEventHandler;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.events.PacketReadEvent;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ListenersUtils {

    /**
     * Call to execute method {@link CoreEventHandler}
     *
     * @since 1.0.0
     *
     * @param listener listener
     * */
    public static void invokeListener(Method listener, Object instance, CoreEvent event, boolean packet) {
        try {
            if (packet) {
                PacketReadEvent readEvent = (PacketReadEvent) event;
                listener.invoke(instance, event, readEvent.getPacket());
            } else {
                listener.invoke(instance, event);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }

}
