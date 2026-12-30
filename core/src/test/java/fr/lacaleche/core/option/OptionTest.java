package fr.lacaleche.core.option;

import fr.lacaleche.core.event.Subscription;
import fr.lacaleche.core.testing.CapturedLogs;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OptionTest {

    private final MemoryStore store = new MemoryStore();
    private final OptionRegistry options = new OptionRegistry(this.store);
    private final List<Object> told = new ArrayList<>();

    @Test
    void hasItsDefaultUntilSomeoneChangesIt() {
        Option<Boolean> physics = this.options.flag("BLOCK_PHYSICS", false);
        assertEquals(false, physics.value());

        physics.set(true);

        assertEquals(true, physics.value());
        assertEquals(true, new OptionRegistry(this.store).flag("BLOCK_PHYSICS", false).value());
    }

    @Test
    void readsAndWritesEveryKindAsText() {
        Option<Boolean> skip = this.options.flag("DN_TIME_SKIP", true);
        Option<Integer> multiplier = this.options.number("DN_SPEED_MULTIPLIER", 2);
        Option<Long> time = this.options.number("DN_TIME_VALUE", 1600L);
        Option<String> hologram = this.options.text("HOLOGRAM_MESSAGE", "hello");
        Option<Cycle> cycle = this.options.choice("DN_TIME_TYPE", Cycle.FIXED);
        assertEquals("true 2 1600 hello FIXED", texts(skip, multiplier, time, hologram, cycle));

        skip.setText("False");
        multiplier.setText("4");
        time.setText("4000000000");
        hologram.setText("<rainbow>Bienvenue sur le serveur !");
        cycle.setText("half_cycle");

        assertEquals(false, skip.value());
        assertEquals(4, multiplier.value());
        assertEquals(4_000_000_000L, time.value());
        assertEquals(Cycle.HALF_CYCLE, cycle.value());
        assertEquals("false 4 4000000000 <rainbow>Bienvenue sur le serveur ! HALF_CYCLE", texts(skip, multiplier, time, hologram, cycle));
    }

    @Test
    void saysWhatToWriteWhenATextDoesNotFit() {
        assertRefuses(this.options.flag("BLOCK_PHYSICS", false), "yes", "'yes' is neither true nor false");
        assertRefuses(this.options.number("DN_SPEED_MULTIPLIER", 2), "fast", "'fast' is not a whole number, or is too large");
        assertRefuses(this.options.choice("DN_TIME_TYPE", Cycle.FIXED), "slow", "'slow' is not one of VANILLA_CYCLE, HALF_CYCLE, FIXED");
    }

    @Test
    void proposesValuesToACommand() {
        assertEquals(List.of("true", "false"), this.options.flag("BLOCK_PHYSICS", false).suggestions());
        assertEquals(List.of("VANILLA_CYCLE", "HALF_CYCLE", "FIXED"), this.options.choice("DN_TIME_TYPE", Cycle.FIXED).suggestions());
        assertEquals(List.of(), this.options.text("HOLOGRAM_MESSAGE", "").suggestions());
    }

    @Test
    void readsTheFlagsCoreTwoWrote() {
        this.store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "1");
        this.store.save("DN_TIME_SKIP", OptionReach.ONE_SERVER, "0");

        assertEquals(true, this.options.flag("BLOCK_PHYSICS", false).value());
        assertEquals(false, this.options.flag("DN_TIME_SKIP", true).value());
    }

    @Test
    void tellsItsListenersOnlyAnotherValue() {
        Option<Integer> speed = this.options.number("DN_SPEED_MULTIPLIER", 2);
        speed.onChange(this.told::add);

        speed.set(2);
        speed.set(3);
        speed.set(3);
        speed.set(4);

        assertEquals(List.of(3, 4), this.told);
    }

    @Test
    void tellsTheLastValueLastWhenTwoThreadsChangeIt() throws InterruptedException {
        Option<Integer> speed = this.options.number("DN_SPEED_MULTIPLIER", 0);
        CountDownLatch firstIsTold = new CountDownLatch(1);
        CountDownLatch secondIsSet = new CountDownLatch(1);
        List<Integer> slow = Collections.synchronizedList(new ArrayList<>());
        List<Integer> next = Collections.synchronizedList(new ArrayList<>());
        speed.onChange(value -> {
            if (value == 1) {
                firstIsTold.countDown();
                await(secondIsSet);
            }
            slow.add(value);
        });
        speed.onChange(next::add);

        Thread other = Thread.ofPlatform().start(() -> speed.set(1));
        await(firstIsTold);
        speed.set(2);
        secondIsSet.countDown();
        other.join();

        assertEquals(2, speed.value());
        assertEquals(2, slow.getLast(), slow.toString());
        assertEquals(2, next.getLast(), next.toString());
    }

    @Test
    void refusesNothingAsAValue() {
        Option<Boolean> physics = this.options.flag("BLOCK_PHYSICS", true);
        physics.onChange(this.told::add);

        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> physics.set(null));

        assertEquals("The option BLOCK_PHYSICS needs a value", refused.getMessage());
        assertEquals(true, physics.value());
        assertEquals(Map.of(), this.store.texts);
        assertEquals(List.of(), this.told);
    }

    @Test
    void readsTheFlagsOfCoreTwo() {
        Option<Boolean> physics = this.options.flag("BLOCK_PHYSICS", false);

        physics.setText("1");
        assertEquals(true, physics.value());

        physics.setText("0");
        assertEquals(false, physics.value());
        assertEquals("false", physics.text());
    }

    @Test
    void runsTheNextListenersWhenOneFails() {
        Option<Boolean> physics = this.options.flag("BLOCK_PHYSICS", false);
        physics.onChange(value -> {
            throw new IllegalStateException("broken listener");
        });
        physics.onChange(value -> {
            throw new StackOverflowError();
        });
        physics.onChange(this.told::add);

        try (CapturedLogs logs = new CapturedLogs()) {
            physics.set(true);

            assertEquals(List.of(true), this.told);
            assertEquals(2, logs.linesWith("failed on the option BLOCK_PHYSICS, the next ones run"));
            assertEquals(2, logs.linesWith(OptionTest.class.getName() + "$$Lambda"));
        }
    }

    @Test
    void tellsNothingToAListenerThatIsClosed() {
        Option<Boolean> physics = this.options.flag("BLOCK_PHYSICS", false);
        List<Subscription> last = new ArrayList<>();
        physics.onChange(value -> last.getFirst().close());
        last.add(physics.onChange(this.told::add));

        physics.set(true);
        physics.set(false);

        assertEquals(List.of(), this.told);
    }

    @Test
    void isFoundWhateverTheCaseOfItsName() {
        Option<Boolean> physics = this.options.ownedBy("blocks").flag("BLOCK_PHYSICS", false);

        assertEquals(Optional.of(physics), this.options.find("block_physics"));
        assertEquals("blocks", physics.owner());
        assertEquals(List.of(physics), this.options.all());
    }

    @Test
    void refusesANameThatIsTaken() {
        this.options.ownedBy("blocks").flag("BLOCK_PHYSICS", false);

        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> this.options.ownedBy("lobby").flag("Block_Physics", true));

        assertEquals("The option BLOCK_PHYSICS is already open, by blocks: give this one another name", refused.getMessage());
    }

    @Test
    void closesWithItsOwner() {
        OwnedOptions blocks = this.options.ownedBy("blocks");
        Option<Boolean> physics = blocks.flag("BLOCK_PHYSICS", false);
        Option<Boolean> other = this.options.flag("OTHER", false);
        physics.onChange(this.told::add);

        blocks.close();

        assertEquals(List.of(other), this.options.all());
        assertThrows(IllegalStateException.class, () -> physics.set(true));
        assertThrows(IllegalStateException.class, () -> blocks.flag("LATE", false));
        assertEquals(List.of(), this.told);
        assertEquals(Map.of(), this.store.texts);
        assertEquals(false, this.options.ownedBy("blocks").flag("BLOCK_PHYSICS", false).value());
    }

    @Test
    void tellsTheStoreHowFarItReaches() {
        this.options.flag("BLOCK_PHYSICS", false).set(true);
        this.options.everywhere().text("HOLOGRAM_MESSAGE", "hello").set("bye");

        assertEquals(Map.of(
                OptionReach.ONE_SERVER, "BLOCK_PHYSICS",
                OptionReach.EVERY_SERVER, "HOLOGRAM_MESSAGE"), this.store.lastNames);
    }

    @Test
    void keepsItsDefaultWhenWhatWasKeptCannotBeRead() {
        this.store.texts.put("DN_TIME_TYPE", "A_CYCLE_OF_LAST_YEAR");

        try (CapturedLogs logs = new CapturedLogs()) {
            Option<Cycle> cycle = this.options.choice("DN_TIME_TYPE", Cycle.FIXED);

            assertEquals(Cycle.FIXED, cycle.value());
            assertEquals(1, logs.linesWith("The option DN_TIME_TYPE keeps its default, FIXED"));
        }
    }

    @Test
    void holdsWithoutItsStore() {
        OptionRegistry broken = new OptionRegistry(new BrokenStore());

        try (CapturedLogs logs = new CapturedLogs()) {
            Option<Boolean> physics = broken.flag("BLOCK_PHYSICS", false);
            physics.onChange(this.told::add);
            physics.set(true);

            assertEquals(true, physics.value());
            assertEquals(List.of(true), this.told);
            assertEquals(1, logs.linesWith("The option BLOCK_PHYSICS is now true, but could not be kept"));
        }
    }

    private static void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(10, TimeUnit.SECONDS));
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static String texts(Option<?>... options) {
        return String.join(" ", List.of(options).stream().map(Option::text).toList());
    }

    private static void assertRefuses(Option<?> option, String text, String message) {
        String before = option.text();

        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> option.setText(text));

        assertTrue(refused.getMessage().startsWith(message), refused.getMessage());
        assertEquals(before, option.text());
    }

    private enum Cycle {
        VANILLA_CYCLE, HALF_CYCLE, FIXED
    }

    private static final class MemoryStore implements OptionStore {

        private final Map<String, String> texts = new HashMap<>();
        private final Map<OptionReach, String> lastNames = new EnumMap<>(OptionReach.class);

        @Override
        public Optional<String> find(String name, OptionReach reach) {
            return Optional.ofNullable(this.texts.get(name));
        }

        @Override
        public void save(String name, OptionReach reach, String text) {
            this.texts.put(name, text);
            this.lastNames.put(reach, name);
        }
    }

    private static final class BrokenStore implements OptionStore {

        @Override
        public Optional<String> find(String name, OptionReach reach) {
            throw new IllegalStateException("no database");
        }

        @Override
        public void save(String name, OptionReach reach, String text) {
            throw new NoClassDefFoundError("com/example/Driver");
        }
    }
}
