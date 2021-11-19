package fr.lacaleche.core.events.utils;

import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.events.annotations.CoreEventHandler;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class ListenersUtils {

    /**
     * Call to execute method {@link CoreEventHandler}
     *
     * @since 2.0.0
     *
     * @param listener listener
     * */
    public static void invokeListener(Method listener, Object instance, CoreEvent event) {
        try {
            listener.invoke(instance, event);
        } catch (IllegalAccessException e) {
            SentryAPIImpl.getInstance().captureException(e);
        } catch (InvocationTargetException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }

}
