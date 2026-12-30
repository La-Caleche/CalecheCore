package fr.lacaleche.core.option;

import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.concurrent.Executor;

/**
 * Keeps the options of a server in a file of its own, a line for each, which staff can also edit while the server is stopped.
 * A server alone with its file is every server: the reach of an option changes nothing here.
 */
public final class FileOptionStore implements OptionStore {

    private final Path file;
    /** Read and changed under its own lock, and never while the file is written: a slow disk holds nobody. */
    private final ConfigurationNode options;
    private final Executor async;

    private FileOptionStore(Path file, ConfigurationNode options, Executor async) {
        this.file = file;
        this.options = options;
        this.async = async;
    }

    /**
     * Reads the file, which is made at the first change when there is none.
     *
     * @param async where a change waits for the disk
     * @throws UncheckedIOException when the file is there and cannot be read: going on would write over it
     */
    public static FileOptionStore open(Path file, Executor async) {
        Path place = file.toAbsolutePath();
        try {
            return new FileOptionStore(place, YamlConfigurationLoader.builder().path(place).build().load(), async);
        } catch (ConfigurateException exception) {
            throw new UncheckedIOException("The options in %s cannot be read: correct the file, or move it away to start from the defaults"
                    .formatted(place), exception);
        }
    }

    @Override
    public Optional<String> find(String name, OptionReach reach) {
        synchronized (this.options) {
            return Optional.ofNullable(this.options.node(name).getString());
        }
    }

    /** @throws IllegalArgumentException when the text holds a character the file could not give back: nothing changes then */
    @Override
    public void save(String name, OptionReach reach, String text) {
        text.codePoints().filter(character -> !isWritable(character)).findFirst().ifPresent(character -> {
            throw new IllegalArgumentException("%s cannot be kept in a file: its text holds the character U+%04X, take it away".formatted(name, character));
        });

        synchronized (this.options) {
            this.options.node(name).raw(text);
        }
        this.async.execute(this::write);
    }

    /** One at a time, and always the last texts: one that the disk refused is written with the next change. */
    private synchronized void write() {
        try {
            this.replaceFile(this.content());
        } catch (IOException exception) {
            throw new UncheckedIOException("The options cannot be kept in %s".formatted(this.file), exception);
        }
    }

    private String content() throws ConfigurateException {
        synchronized (this.options) {
            return YamlConfigurationLoader.builder().nodeStyle(NodeStyle.BLOCK).buildAndSaveString(this.options);
        }
    }

    /** Whole or not at all: a disk that is full leaves the file that was there. */
    private void replaceFile(String content) throws IOException {
        Path target = Files.exists(this.file) ? this.file.toRealPath() : this.file;
        Path whole = target.resolveSibling(target.getFileName() + ".tmp");
        Files.createDirectories(target.getParent());
        try {
            Files.writeString(whole, content);
            Files.move(whole, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(whole);
        }
    }

    /** YAML has no way to write a control character, half an emoji, nor what Unicode keeps for itself. */
    private static boolean isWritable(int character) {
        if (character == '\t' || character == '\n') return true;

        int type = Character.getType(character);
        return type != Character.CONTROL && type != Character.SURROGATE && character != 0xFFFE && character != 0xFFFF;
    }
}
