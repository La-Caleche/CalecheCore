package fr.lacaleche.core.settings;

import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

/** A settings file that cannot be used. Its message is for the person who writes the file. */
public final class SettingsException extends RuntimeException {

    private final transient List<String> mistakes;

    SettingsException(Path file, List<String> mistakes) {
        super("%s cannot be used:%s".formatted(file.toAbsolutePath(), mistakes.stream()
                .map(mistake -> "\n - " + mistake)
                .collect(Collectors.joining())));
        this.mistakes = List.copyOf(mistakes);
    }

    /** Every mistake of the file, each with its path and what to write. */
    public List<String> mistakes() {
        return this.mistakes;
    }
}
