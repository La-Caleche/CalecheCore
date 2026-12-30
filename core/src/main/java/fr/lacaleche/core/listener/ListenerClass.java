package fr.lacaleche.core.listener;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * The methods of a listener that have one annotation, and what is wrong with them. It serves whoever gives a listener
 * something to hear: events here, packets in core-redis. They read the methods, {@link ListenerMethod#refuse refuse} those
 * they cannot serve, then call {@link #refuseIfWrong()} before they give anything to any of them.
 *
 * <p>Only the methods of the class itself are read, private ones included. A parent that has some is a mistake, as it is for
 * a command class.
 */
public final class ListenerClass<A extends Annotation> {

    private final Class<?> type;
    private final List<String> mistakes = new ArrayList<>();
    private final List<ListenerMethod<A>> methods = new ArrayList<>();

    /** @param annotation one that is marked with {@link HandlerAnnotation} */
    public ListenerClass(Object listener, Class<A> annotation) {
        this.type = listener.getClass();
        parentsOf(this.type).forEach(this::refuseHandlersOf);
        this.read(listener, annotation);
    }

    /** Whether a method of this class or of one of its parents has the annotation. */
    public static boolean has(Class<?> type, Class<? extends Annotation> annotation) {
        return Stream.concat(Stream.of(type), parentsOf(type).stream())
                .flatMap(each -> methodsOf(each).stream())
                .anyMatch(method -> method.isAnnotationPresent(annotation));
    }

    private void refuseHandlersOf(Class<?> parent) {
        methodsOf(parent).stream().flatMap(method -> handlersOn(method).stream()).distinct().forEach(annotation ->
                this.tell(nameOf(this.type), "its parent %s has methods with @%s, which are not read".formatted(nameOf(parent), annotation.getSimpleName()),
                        "Put them in a class of their own, and add an object of it"));
    }

    private void read(Object listener, Class<A> annotation) {
        List<Method> declared = methodsOf(this.type);
        if (declared.stream().noneMatch(method -> method.isAnnotationPresent(annotation))) {
            this.tell(nameOf(this.type), "none of its methods has @%s".formatted(annotation.getSimpleName()), "Put it on those that hear something");
        }
        for (Method method : declared) {
            for (Class<? extends Annotation> other : handlersOn(method)) {
                if (other == annotation) continue;
                this.tell(this.nameOf(method), "it has @%s, and only @%s is read here".formatted(other.getSimpleName(), annotation.getSimpleName()),
                        "Make one class for each");
            }
            if (method.isAnnotationPresent(annotation)) this.read(listener, method, method.getAnnotation(annotation));
        }
    }

    private void read(Object listener, Method method, A annotation) {
        String name = this.nameOf(method);
        if (Modifier.isStatic(method.getModifiers())) {
            this.tell(name, "it is static", "Take static away: the object that is given hears");
        }
        if (method.getReturnType() != void.class) {
            this.tell(name, "it returns %s, which nobody reads".formatted(method.getReturnType().getSimpleName()), "Make it void");
        }
        if (method.getParameterCount() != 1) {
            this.tell(name, "it takes %d parameters".formatted(method.getParameterCount()), "Give it exactly one, what it hears");
            return;
        }
        this.methods.add(new ListenerMethod<>(listener, method, annotation, name, (problem, remedy) -> this.tell(name, problem, remedy)));
    }

    /** Those that take one thing, in the order of their names. What they take is still to be read when something else is wrong. */
    public List<ListenerMethod<A>> methods() {
        return List.copyOf(this.methods);
    }

    /** @throws IllegalArgumentException if there was a mistake. The message holds them all, one a line, with what to write */
    public void refuseIfWrong() {
        if (this.mistakes.isEmpty()) return;

        throw new IllegalArgumentException(nameOf(this.type) + " was not added:\n" + String.join("\n", this.mistakes));
    }

    private void tell(String place, String problem, String remedy) {
        this.mistakes.add("- %s: %s. %s.".formatted(place, problem, remedy));
    }

    /** Sorted, as Java promises no order. The compiler copies the annotations on the methods it adds: they are left out. */
    private static List<Method> methodsOf(Class<?> type) {
        return Arrays.stream(type.getDeclaredMethods())
                .filter(method -> !method.isSynthetic())
                .sorted(Comparator.comparing(Method::getName).thenComparing(Method::toGenericString))
                .toList();
    }

    private static List<Class<? extends Annotation>> handlersOn(Method method) {
        return Arrays.stream(method.getAnnotations())
                .<Class<? extends Annotation>>map(Annotation::annotationType)
                .filter(type -> type.isAnnotationPresent(HandlerAnnotation.class))
                .toList();
    }

    /** Its parent classes and all their interfaces. */
    private static Set<Class<?>> parentsOf(Class<?> type) {
        Set<Class<?>> parents = new LinkedHashSet<>();
        addParents(type, parents);
        return parents;
    }

    private static void addParents(Class<?> type, Set<Class<?>> parents) {
        List<Class<?>> closest = new ArrayList<>(List.of(type.getInterfaces()));
        if (type.getSuperclass() != null) closest.addFirst(type.getSuperclass());
        for (Class<?> parent : closest) {
            if (parents.add(parent)) addParents(parent, parents);
        }
    }

    private String nameOf(Method method) {
        return nameOf(this.type) + "." + method.getName();
    }

    /** As the messages name a class: an anonymous one has no short name. */
    public static String nameOf(Class<?> type) {
        return type.isAnonymousClass() ? type.getName() : type.getSimpleName();
    }
}
