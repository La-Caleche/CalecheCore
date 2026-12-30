package fr.lacaleche.core.serial;

import fr.lacaleche.core.serial.type.SerialName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SerializerTest {

    private final Serializer serializer = new Serializer();

    @ParameterizedTest
    @CsvSource(delimiter = '|', quoteCharacter = '`', textBlock = """
            {"id":"nobody"}      | Player.id is "nobody", not a UUID
            {"id":3}             | Player.id is 3, not a UUID
            {"rank":"KING"}      | Player.rank is "KING", which is not one of [GUEST, STAFF]
            {"level":"high"}     | Player.level is "high", not a whole number
            {"level":3000000000} | Player.level is 3000000000, not a whole number
            {"level":1.5}        | Player.level is 1.5, not a whole number
            {"friends":["a"]}    | Player.friends is an array, not a list as Core 2 writes it
            {"friends":{"a":1}}  | Player.friends is an object, not a list as Core 2 writes it
            {"home":"here"}      | Home is "here", not an object
            [1]                  | Not an object: array
            "hunter2"            | Not an object: string
            """)
    void saysWhatIsWrongAndWhere(String text, String message) {
        SerialException exception = assertThrows(SerialException.class, () -> this.serializer.read(text, Player.class));

        assertEquals(message, exception.getMessage());
    }

    /** JSON has no number for them, and Core 2 writes them as texts. */
    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1.5})
    void readsBackEveryNumber(double number) {
        String text = this.serializer.write(new Speed(number));

        assertEquals(new Speed(number), this.serializer.read(text, Speed.class));
    }

    @Test
    void refusesWhatIsNotJson() {
        this.assertRefused("hunter2", "Not a JSON text, from its character 1");
        this.assertRefused("{\"id\":3", "Not a JSON text, from its character 8");
        this.assertRefused("", "Not an object: missing");
        this.assertRefused("[".repeat(2000), "Not a JSON text");
    }

    @Test
    void showsOnlyTheStartOfALongValue() {
        SerialException exception = assertThrows(SerialException.class,
                () -> this.serializer.read("{\"level\":\"" + "x".repeat(500) + "\"}", Player.class));

        assertEquals("Player.level is \"" + "x".repeat(39) + "..., not a whole number", exception.getMessage());
    }

    @Test
    void readsATextOfAnotherVersion() {
        Player player = this.serializer.read("{\"level\":4,\"fieldOfLater\":{\"__class\":\"java.lang.Runtime\"}}", Player.class);

        assertEquals(new Player(null, null, 4, null, null), player);
    }

    @Test
    void tellsEveryMistakeOfARecord() {
        SerialException exception = assertThrows(SerialException.class, () -> this.serializer.check(Wrong.class));

        assertTrue(exception.getMessage().contains("speed is a float"), exception.getMessage());
        assertTrue(exception.getMessage().contains("names is a java.util.Collection<java.lang.String>"), exception.getMessage());
        assertTrue(exception.getMessage().contains("anything is a java.lang.Object"), exception.getMessage());
        assertThrows(SerialException.class, () -> this.serializer.check(Unnamed.class));
    }

    @Test
    void looksIntoTheRecordsOfARecord() {
        this.assertChecked(false, Deep.class);
        this.assertChecked(true, Tree.class);
        this.assertChecked(true, Player.class);
    }

    @Test
    void checksWhatIsNotARecord() throws NoSuchFieldException {
        this.assertChecked(true, String.class);
        this.assertChecked(true, listOf("players"));
        this.assertChecked(false, listOf("wrongs"));
        this.assertChecked(false, listOf("wildcards"));
        this.assertChecked(false, listOf("lists"));
        this.assertChecked(false, Float.class);
        this.assertChecked(false, List.class);
    }

    @Test
    void refusesAMapCoreTwoWouldLose() {
        assertThrows(SerialException.class, () -> this.serializer.write(new Packs(Map.of("occamy-pack", "0a1b"))));
    }

    @Test
    void refusesNothingInAList() {
        SerialException exception = assertThrows(SerialException.class,
                () -> this.serializer.write(new Player(null, null, 0, new ArrayList<>(Arrays.asList("a", null)), null)));

        assertEquals("Player.friends cannot be written: it holds nothing where a value is needed", exception.getMessage());
    }

    private void assertRefused(String text, String message) {
        SerialException exception = assertThrows(SerialException.class, () -> this.serializer.read(text));

        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause(), "Jackson quotes the text in its own message");
    }

    private void assertChecked(boolean right, Type type) {
        if (right) this.serializer.check(type);
        else assertThrows(SerialException.class, () -> this.serializer.check(type));
    }

    private static Type listOf(String field) throws NoSuchFieldException {
        return Lists.class.getDeclaredField(field).getGenericType();
    }

    enum Rank { GUEST, STAFF }

    record Lists(List<Player> players, List<Wrong> wrongs, List<? extends Player> wildcards, List<List<String>> lists) {
    }

    @SerialName("test.Deep")
    record Deep(List<Middle> middles) {
    }

    @SerialName("test.Middle")
    record Middle(Wrong wrong) {
    }

    @SerialName("test.Tree")
    record Tree(String name, List<Tree> branches, Tree parent) {
    }

    @SerialName("test.Player")
    record Player(UUID id, Rank rank, int level, List<String> friends, Home home) {
    }

    @SerialName("test.Speed")
    record Speed(double value) {
    }

    @SerialName("test.Home")
    record Home(String world) {
    }

    @SerialName("test.Packs")
    record Packs(Map<String, String> packs) {
    }

    @SerialName("test.Wrong")
    record Wrong(String right, float speed, Collection<String> names, Object anything) {
    }

    record Unnamed(String text) {
    }
}
