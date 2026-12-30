package fr.lacaleche.core.listener;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** A method of a listener, which takes what it hears. */
public final class ListenerMethod<A extends Annotation> implements Consumer<Object> {

    private final Object listener;
    private final Method method;
    private final A annotation;
    private final String name;
    private final BiConsumer<String, String> mistakes;

    ListenerMethod(Object listener, Method method, A annotation, String name, BiConsumer<String, String> mistakes) {
        this.listener = listener;
        this.method = method;
        this.annotation = annotation;
        this.name = name;
        this.mistakes = mistakes;
        // It need not be public, nor its class.
        method.setAccessible(true);
    }

    /** How the logs name a handler: {@code PlayerListener.onJoin}, or its class when it is not a method of a listener. */
    public static String nameOf(Object handler) {
        return handler instanceof ListenerMethod<?> method ? method.name : handler.getClass().getName();
    }

    public A annotation() {
        return this.annotation;
    }

    /** What the method takes, as it is written. Anything but a {@link Class} is a generic type. */
    public Type parameter() {
        return this.method.getGenericParameterTypes()[0];
    }

    /**
     * Says that this method cannot hear anything, for {@link ListenerClass#refuseIfWrong()} to tell it with the others.
     *
     * @param problem what is wrong
     * @param remedy  what to write instead. Both without their final point
     */
    public void refuse(String problem, String remedy) {
        this.mistakes.accept(problem, remedy);
    }

    /** Calls the method. What it throws comes out as it is, even a checked exception that nothing here announces. */
    @Override
    public void accept(Object heard) {
        try {
            this.method.invoke(this.listener, heard);
        } catch (InvocationTargetException exception) {
            throw ListenerMethod.<RuntimeException>asItIs(exception.getCause());
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @SuppressWarnings("unchecked") // The compiler believes in T, and the machine does not look at it.
    private static <T extends Throwable> T asItIs(Throwable thrown) throws T {
        throw (T) thrown;
    }
}
