package fr.lacaleche.core.sql.model;

import fr.lacaleche.core.sql.fixture.AbstractRank;
import fr.lacaleche.core.sql.fixture.PlatformRank;
import fr.lacaleche.core.sql.fixture.Warp;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClassMatcherTest {

    private final ClassMatcher matches = new ClassMatcher().registerMatch(AbstractRank.class, PlatformRank.class);

    @Test
    void givesThePlatformsOwnClass() {
        assertEquals(PlatformRank.class, this.matches.match(AbstractRank.class));
        assertEquals(Warp.class, this.matches.match(Warp.class));
    }

    /** Array classes, because there are many of them. */
    @Test
    void keepsOneOfTwoMatchesMadeAtOnce() throws InterruptedException {
        List<Class<?>> classes = ClassMatcherTest.manyClasses();
        ClassMatcher raced = new ClassMatcher();
        CyclicBarrier together = new CyclicBarrier(2);
        AtomicInteger refused = new AtomicInteger();

        Runnable register = () -> {
            for (Class<?> type : classes) {
                try {
                    together.await();
                    ClassMatcherTest.registerItself(raced, type);
                } catch (IllegalArgumentException exception) {
                    refused.incrementAndGet();
                } catch (InterruptedException | BrokenBarrierException exception) {
                    throw new IllegalStateException(exception);
                }
            }
        };
        Thread other = Thread.ofPlatform().start(register);
        register.run();
        other.join();

        assertEquals(classes.size(), refused.get());
    }

    @Test
    void refusesASecondMatch() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> this.matches.registerMatch(AbstractRank.class, PlatformRank.class));

        assertEquals("%s is already replaced by %s".formatted(AbstractRank.class.getName(), PlatformRank.class.getName()), exception.getMessage());
    }

    private static <T> void registerItself(ClassMatcher matches, Class<T> type) {
        matches.registerMatch(type, type);
    }

    private static List<Class<?>> manyClasses() {
        List<Class<?>> classes = new ArrayList<>();
        for (Class<?> element : List.of(int.class, long.class, short.class, byte.class, char.class, boolean.class, float.class, double.class, String.class)) {
            Class<?> array = element;
            for (int dimensions = 1; dimensions < 255; dimensions++) {
                array = array.arrayType();
                classes.add(array);
            }
        }
        return classes;
    }
}
