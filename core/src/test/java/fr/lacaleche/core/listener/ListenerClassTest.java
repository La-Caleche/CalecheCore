package fr.lacaleche.core.listener;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListenerClassTest {

    @HandlerAnnotation
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface Hears {

        String value() default "";
    }

    @HandlerAnnotation
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    @interface HearsElse {
    }

    static final class Texts {

        private final List<String> heard = new ArrayList<>();

        @Hears("the second")
        void second(String text) {
            this.heard.add("second " + text);
        }

        @Hears("the first")
        private void first(String text) {
            this.heard.add("first " + text);
        }

        void other(String text) {
            this.heard.add("other " + text);
        }
    }

    @Test
    void readsTheMethodsThatHaveTheAnnotationByName() {
        Texts texts = new Texts();
        ListenerClass<Hears> listener = new ListenerClass<>(texts, Hears.class);

        listener.refuseIfWrong();
        listener.methods().forEach(method -> method.accept("a"));

        assertEquals(List.of("first a", "second a"), texts.heard);
        assertEquals(List.of("Texts.first", "Texts.second"), listener.methods().stream().map(ListenerMethod::nameOf).toList());
        assertEquals("the first", listener.methods().getFirst().annotation().value());
        assertSame(String.class, listener.methods().getFirst().parameter());
    }

    interface Heard<T> {

        void hear(T text);
    }

    /** The compiler adds a second {@code hear}, that takes an Object and has the annotation too. */
    static final class Bridged implements Heard<String> {

        private final List<String> heard = new ArrayList<>();

        @Override
        @Hears
        public void hear(String text) {
            this.heard.add(text);
        }
    }

    @Test
    void readsAMethodOfAGenericParentOnce() {
        Bridged bridged = new Bridged();
        ListenerClass<Hears> listener = new ListenerClass<>(bridged, Hears.class);

        listener.refuseIfWrong();
        listener.methods().forEach(method -> method.accept("a"));

        assertEquals(List.of("a"), bridged.heard);
    }

    static final class Failing {

        @Hears
        void hear(String text) throws IOException {
            throw new IOException(text);
        }
    }

    @Test
    void letsTheExceptionOfTheMethodOutAsItIs() {
        ListenerMethod<Hears> method = new ListenerClass<>(new Failing(), Hears.class).methods().getFirst();

        assertEquals("disk", assertThrows(IOException.class, () -> method.accept("disk")).getMessage());
    }

    static final class Wrong {

        @Hears
        static void shared(String text) {
        }

        @Hears
        boolean answers(String text) {
            return true;
        }

        @Hears
        void takesNothing() {
        }

        @Hears
        void takesTwo(String text, int number) {
        }

        @Hears
        void right(String text) {
        }

        @Hears
        static int wrongThrice(int number) {
            return 0;
        }

        @Hears
        @HearsElse
        void hearsBoth(String text) {
        }
    }

    @Test
    void tellsEveryMistakeAtOnce() {
        ListenerClass<Hears> listener = new ListenerClass<>(new Wrong(), Hears.class);
        for (ListenerMethod<Hears> method : listener.methods())
            if (method.parameter() == int.class) method.refuse("nobody says a number", "Take a text");

        assertEquals("""
                Wrong was not added:
                - Wrong.answers: it returns boolean, which nobody reads. Make it void.
                - Wrong.hearsBoth: it has @HearsElse, and only @Hears is read here. Make one class for each.
                - Wrong.shared: it is static. Take static away: the object that is given hears.
                - Wrong.takesNothing: it takes 0 parameters. Give it exactly one, what it hears.
                - Wrong.takesTwo: it takes 2 parameters. Give it exactly one, what it hears.
                - Wrong.wrongThrice: it is static. Take static away: the object that is given hears.
                - Wrong.wrongThrice: it returns int, which nobody reads. Make it void.
                - Wrong.wrongThrice: nobody says a number. Take a text.""",
                assertThrows(IllegalArgumentException.class, listener::refuseIfWrong).getMessage());
    }

    static final class Silent {

        @HearsElse
        void hear(String text) {
        }
    }

    @Test
    void refusesAClassWithoutTheAnnotation() {
        ListenerClass<Hears> listener = new ListenerClass<>(new Silent(), Hears.class);

        assertEquals("""
                Silent was not added:
                - Silent: none of its methods has @Hears. Put it on those that hear something.
                - Silent.hear: it has @HearsElse, and only @Hears is read here. Make one class for each.""",
                assertThrows(IllegalArgumentException.class, listener::refuseIfWrong).getMessage());
    }

    static class Parent {

        @Hears
        void inherited(String text) {
        }
    }

    static final class Child extends Parent implements ElseByDefault {

        @Hears
        void own(String text) {
        }
    }

    interface ElseByDefault {

        @HearsElse
        default void hearElse(String text) {
        }
    }

    /** As Commander does: which one runs would depend on what the child overrides. */
    @Test
    void refusesAParentThatHasTheAnnotationToo() {
        ListenerClass<Hears> listener = new ListenerClass<>(new Child(), Hears.class);

        assertEquals("""
                Child was not added:
                - Child: its parent Parent has methods with @Hears, which are not read. Put them in a class of their own, and add an object of it.
                - Child: its parent ElseByDefault has methods with @HearsElse, which are not read. Put them in a class of their own, and add an object of it.""",
                assertThrows(IllegalArgumentException.class, listener::refuseIfWrong).getMessage());
    }

    @Test
    void saysWhetherAClassHasTheAnnotationItsParentsIncluded() {
        assertTrue(ListenerClass.has(Texts.class, Hears.class));
        assertTrue(ListenerClass.has(new Parent() { }.getClass(), Hears.class));
        assertFalse(ListenerClass.has(Texts.class, HearsElse.class));
        assertFalse(ListenerClass.has(Object.class, Hears.class));
    }

    @Test
    void namesAHandlerByItsMethodOrByItsClass() {
        Consumer<String> lambda = text -> { };

        assertEquals("Texts.first", ListenerMethod.nameOf(new ListenerClass<>(new Texts(), Hears.class).methods().getFirst()));
        assertEquals(lambda.getClass().getName(), ListenerMethod.nameOf(lambda));
    }
}
