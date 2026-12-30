package fr.lacaleche.core.option;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileOptionStoreTest {

    @TempDir
    private Path folder;
    private Path file;

    @BeforeEach
    void nameTheFile() {
        this.file = this.folder.resolve("options.yml");
    }

    /** A store that writes at once, on the thread that changes an option. */
    private FileOptionStore open() {
        return FileOptionStore.open(this.file, Runnable::run);
    }

    @Test
    void findsNothingAndWritesNoFileUntilAChange() {
        FileOptionStore store = this.open();

        assertEquals(Optional.empty(), store.find("BLOCK_PHYSICS", OptionReach.ONE_SERVER));
        assertFalse(Files.exists(this.file));
    }

    @Test
    void findsAtTheNextStartWhatItSaved() throws IOException {
        List<String> texts = List.of("true", "1600", "FIXED", "", " spaces ", "<rainbow>Bienvenue: #1 \"d'été\" !", "two\nlines", "yes",
                "\uD83D\uDE00\t\u2028\uFEFF é", "null", "~", "- a", "{", "#", "'", "\\");
        FileOptionStore store = this.open();
        for (int index = 0; index < texts.size(); index++) store.save("OPTION_" + index, OptionReach.ONE_SERVER, texts.get(index));

        FileOptionStore next = this.open();

        for (int index = 0; index < texts.size(); index++) {
            assertEquals(Optional.of(texts.get(index)), next.find("OPTION_" + index, OptionReach.ONE_SERVER));
        }
        try (Stream<Path> files = Files.list(this.folder)) {
            assertEquals(List.of(this.file), files.toList());
        }
    }

    @Test
    void readsWhatStaffWroteByHandAndKeepsWhatNobodyOpens() throws IOException {
        Files.writeString(this.file, "BLOCK_PHYSICS: true\nDN_TIME_VALUE: 6000\nOF_A_MODULE_THAT_IS_OFF: kept\n");
        FileOptionStore store = this.open();

        assertEquals(Optional.of("true"), store.find("BLOCK_PHYSICS", OptionReach.ONE_SERVER));
        assertEquals(Optional.of("6000"), store.find("DN_TIME_VALUE", OptionReach.ONE_SERVER));

        store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "false");

        assertEquals(Optional.of("kept"), this.open().find("OF_A_MODULE_THAT_IS_OFF", OptionReach.ONE_SERVER));
    }

    @ParameterizedTest
    @ValueSource(strings = {"half an emoji \uD83D", "\uDE00 the other half", "bell \u0007", "colour \u001B[31m", "return \r", "\u0000", "\u0085", "\uFFFF"})
    void keepsTheFileAsItIsWhenATextCannotBeWritten(String text) throws IOException {
        FileOptionStore store = this.open();
        store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "true");
        store.save("HOLOGRAM_MESSAGE", OptionReach.ONE_SERVER, "hello");
        String before = Files.readString(this.file);

        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
                () -> store.save("HOLOGRAM_MESSAGE", OptionReach.ONE_SERVER, text));

        assertTrue(refused.getMessage().contains("HOLOGRAM_MESSAGE"), refused.getMessage());
        assertEquals(before, Files.readString(this.file));
        assertEquals(Optional.of("hello"), store.find("HOLOGRAM_MESSAGE", OptionReach.ONE_SERVER));
        assertThrows(RuntimeException.class, () -> store.save("NEVER_KEPT", OptionReach.ONE_SERVER, text));
        store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "false");
        FileOptionStore next = this.open();
        assertEquals(Optional.of("false"), next.find("BLOCK_PHYSICS", OptionReach.ONE_SERVER));
        assertEquals(Optional.of("hello"), next.find("HOLOGRAM_MESSAGE", OptionReach.ONE_SERVER));
        assertEquals(Optional.empty(), next.find("NEVER_KEPT", OptionReach.ONE_SERVER));
    }

    @Test
    void leavesTheFileAsItIsWhenTheDiskRefusesAndWritesAllAtTheNextChange() throws IOException {
        FileOptionStore store = this.open();
        store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "true");
        String before = Files.readString(this.file);
        Path inTheWay = Files.createDirectory(this.file.resolveSibling(this.file.getFileName() + ".tmp"));
        Files.createFile(inTheWay.resolve("taken"));

        assertThrows(UncheckedIOException.class, () -> store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "false"));

        assertEquals(before, Files.readString(this.file));

        Files.delete(inTheWay.resolve("taken"));
        Files.delete(inTheWay);
        store.save("BLOCK_GROW", OptionReach.ONE_SERVER, "true");
        assertEquals(Optional.of("false"), this.open().find("BLOCK_PHYSICS", OptionReach.ONE_SERVER));
        assertEquals(Optional.of("true"), this.open().find("BLOCK_GROW", OptionReach.ONE_SERVER));
    }

    @Test
    void writesTheLastTextOffTheThreadThatChangesIt() {
        List<Runnable> waiting = new ArrayList<>();
        FileOptionStore store = FileOptionStore.open(this.file, waiting::add);

        store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "true");
        store.save("BLOCK_PHYSICS", OptionReach.ONE_SERVER, "false");

        assertEquals(Optional.of("false"), store.find("BLOCK_PHYSICS", OptionReach.ONE_SERVER));
        assertFalse(Files.exists(this.file));

        waiting.getFirst().run();
        assertEquals(Optional.of("false"), this.open().find("BLOCK_PHYSICS", OptionReach.ONE_SERVER));
    }

    @Test
    void refusesAFileItCannotReadAndLeavesItAsItIs() throws IOException {
        String broken = "BLOCK_PHYSICS: \"true\n";
        Files.writeString(this.file, broken);

        UncheckedIOException refused = assertThrows(UncheckedIOException.class, () -> this.open());

        assertTrue(refused.getMessage().contains(this.file.toString()), refused.getMessage());
        assertEquals(broken, Files.readString(this.file));
    }
}
