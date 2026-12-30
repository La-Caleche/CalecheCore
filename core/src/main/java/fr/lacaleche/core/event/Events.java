package fr.lacaleche.core.event;

import fr.lacaleche.core.listener.ListenerClass;
import fr.lacaleche.core.listener.ListenerMethod;

import java.lang.reflect.ParameterizedType;
import java.util.function.Consumer;

/**
 * Announces what happens on the server to whoever listens.
 * An event is any object, a record most of the time.
 */
public interface Events {

    /**
     * Gives a listener the events its {@link CoreEventHandler} methods take. Each hears as {@link #on} says.
     *
     * @return close it for the whole listener to stop hearing
     * @throws IllegalArgumentException when a method could not hear anything, or when there is none. The message holds
     *                                  everything that is wrong in the class, and none of its methods hears anything
     */
    default Subscription add(Object listener) {
        ListenerClass<CoreEventHandler> read = new ListenerClass<>(listener, CoreEventHandler.class);
        for (ListenerMethod<CoreEventHandler> method : read.methods()) {
            String taken = method.parameter().getTypeName();
            if (method.parameter() instanceof ParameterizedType)
                method.refuse("it takes a %s, and an event does not keep what is between < and >".formatted(taken), "Take an event that is not generic");
            else if (!(method.parameter() instanceof Class<?> type) || EventBus.isNeverCalled(type))
                method.refuse("no event is exactly a %s, so it would never run".formatted(taken), "Take the class of the event itself");
        }
        read.refuseIfWrong();

        return Subscription.all(read.methods().stream()
                .map(method -> this.on((Class<?>) method.parameter(), method.annotation().priority(), method))
                .toList());
    }

    /** Listens with {@link EventPriority#NORMAL}. */
    default <E> Subscription on(Class<E> type, Consumer<? super E> handler) {
        return this.on(type, EventPriority.NORMAL, handler);
    }

    /**
     * Listens to the events of exactly this class: the handler of a parent class does not receive its children.
     * Handlers of the same priority run in the order they were given.
     *
     * @throws IllegalArgumentException for an interface, an abstract class or {@link Object}, which no event is exactly
     */
    <E> Subscription on(Class<E> type, EventPriority priority, Consumer<? super E> handler);

    /**
     * Whether somebody hears the events of exactly this class. To ask before an event that comes very often: nobody
     * listens most of the time, and it need not be made.
     */
    boolean isHeard(Class<?> type);

    /**
     * Runs the handlers of this event now, on the thread that calls. One that fails is logged, and the next ones run.
     *
     * @return the same event, to read what the handlers made of it
     */
    <E> E call(E event);
}
