package fr.lacaleche.core.message;

import fr.lacaleche.core.testing.CapturedLogs;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MessagesTest {

    private final Messages messages = new Messages("fr", List.of(
            source(Map.of(
                    "fr welcome", "Bienvenue (base)",
                    "en only_in_the_database", "From the database")),
            source(Map.of(
                    "fr welcome", "Bienvenue (jar)",
                    "en welcome", "Welcome (jar)",
                    "fr quit", "Au revoir",
                    "fr list", "#{count} warps, dont #{name} : #{name} #{unknown} #name #{} {count}"))));

    @Test
    void looksInItsSourcesInOrder() {
        assertEquals("Bienvenue (base)", this.messages.text("fr", "welcome"));
        assertEquals("Welcome (jar)", this.messages.text("en", "welcome"));
        assertEquals("From the database", this.messages.text("en", "only_in_the_database"));
    }

    @Test
    void fallsBackOnTheDefaultLocale() {
        assertEquals("Au revoir", this.messages.text("en", "quit"));
        assertEquals("Au revoir", this.messages.text("a locale nobody wrote", "quit"));
    }

    @Test
    void showsAMissingKeyAndLogsItOnce() {
        try (CapturedLogs logs = new CapturedLogs()) {
            assertEquals("pipe.command.lost", this.messages.text("fr", "pipe.command.lost"));
            assertEquals("pipe.command.lost", this.messages.text("en", "pipe.command.lost", Map.of("name", "spawn")));

            assertEquals(1, logs.linesWith("pipe.command.lost"));
        }
    }

    @Test
    void fillsTheArgumentsAndLeavesWhatItDoesNotKnow() {
        assertEquals("3 warps, dont spawn : spawn #{unknown} #name #{} {count}",
                this.messages.text("fr", "list", Map.of("count", 3, "name", "spawn", "unused", true)));
    }

    @Test
    void doesNotFillWhatAPlayerTyped() {
        assertEquals("$1 \\ warps, dont #{count} : #{count} #{unknown} #name #{} {count}",
                this.messages.text("fr", "list", Map.of("count", "$1 \\", "name", "#{count}")));
    }

    private static MessageSource source(Map<String, String> texts) {
        return (locale, key) -> Optional.ofNullable(texts.get(locale + " " + key));
    }
}
