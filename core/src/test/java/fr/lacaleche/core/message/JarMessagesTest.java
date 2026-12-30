package fr.lacaleche.core.message;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JarMessagesTest {

    @TempDir
    private Path folder;

    @Test
    void readsTheKeysOfEachLocale() throws IOException {
        this.write("mod", "fr", """
                # Les textes
                pipe.command.list: "Modules de #{module} : été"
                pipe.command.list.empty: 'Rien'
                warps:
                  created: Warp créé
                  "lines": |
                    Un #{name}
                    deux
                """);
        this.write("mod", "en", "pipe.command.list: \"Modules of #{module}\"\n");

        JarMessages messages = this.read("fr", "en");

        assertEquals(Optional.of("Modules de #{module} : été"), messages.find("fr", "pipe.command.list"));
        assertEquals(Optional.of("Rien"), messages.find("fr", "pipe.command.list.empty"));
        assertEquals(Optional.of("Warp créé"), messages.find("fr", "warps.created"));
        assertEquals(Optional.of("Un #{name}\ndeux\n"), messages.find("fr", "warps.lines"));
        assertEquals(Optional.of("Modules of #{module}"), messages.find("en", "pipe.command.list"));
        assertEquals(Optional.empty(), messages.find("en", "warps.created"));
        assertEquals(Optional.empty(), messages.find("de", "warps.created"));
    }

    @Test
    void readsAnArgumentInATextOfSeveralLines() throws IOException {
        this.write("mod", "fr", """
                help: |
                  Nom : #{name}
                  #{count} warps
                folded: >
                  Nom : #{name}
                """);
        this.write("library", "fr", """
                help: |
                  Texte : #{hidden} par le mod
                """);

        JarMessages messages = this.read("fr");

        assertEquals(Optional.of("Nom : #{name}\n#{count} warps\n"), messages.find("fr", "help"));
        assertEquals(Optional.of("Nom : #{name}\n"), messages.find("fr", "folded"));
    }

    @Test
    void joinsTheFilesOfSeveralJars() throws IOException {
        this.write("mod", "fr", "shared: \"Du mod\"\nof_the_mod: \"Mod\"\n");
        this.write("library", "fr", "shared: \"De la bibliothèque\"\nof_the_library: \"Bibliothèque\"\n");

        JarMessages messages = this.read("fr");

        assertEquals(Optional.of("Du mod"), messages.find("fr", "shared"));
        assertEquals(Optional.of("Mod"), messages.find("fr", "of_the_mod"));
        assertEquals(Optional.of("Bibliothèque"), messages.find("fr", "of_the_library"));
    }

    /** A library in the jar of a plugin: one file cannot be at the place of the other. */
    @Test
    void readsTheFirstFolderFirst() throws IOException {
        this.write("mod", "fr", "shared: \"Du plugin\"\n");
        this.write("mod", "pipe/fr", "shared: \"De la bibliothèque\"\nof_the_library: \"Bibliothèque\"\n");
        this.write("mod", "pipe/en", "of_the_library: \"Library\"\n");

        JarMessages messages = this.read(List.of("lang", "lang/pipe"), "fr", "en");

        assertEquals(Optional.of("Du plugin"), messages.find("fr", "shared"));
        assertEquals(Optional.of("Bibliothèque"), messages.find("fr", "of_the_library"));
        assertEquals(Optional.of("Library"), messages.find("en", "of_the_library"));
        String message = assertThrows(IllegalArgumentException.class, () -> this.read(List.of("lang", "lang/pipe"), "de")).getMessage();
        assertTrue(message.contains("lang/de.yml or lang/pipe/de.yml: no such file"), message);
    }

    @Test
    void tellsEveryMistakeOfEveryFile() throws IOException {
        this.write("mod", "fr", """
                good: "Warp #{name}"
                also_good: <red>Warp#{name}
                cut: Warp #{name} créé
                lost: #{name}
                yes_or_no: yes
                """);
        this.write("mod", "en", "broken: \"no end\n");

        String message = assertThrows(IllegalArgumentException.class, () -> this.read("fr", "en", "de")).getMessage();

        assertTrue(message.contains("lang/fr.yml, line 3: write the text between quotes"), message);
        assertTrue(message.contains("lang/fr.yml, line 4: write the text between quotes"), message);
        assertTrue(message.contains("lang/fr.yml, yes_or_no: "), message);
        assertTrue(message.contains("lang/en.yml is not YAML: "), message);
        assertTrue(message.contains("lang/de.yml: no such file"), message);
        assertTrue(!message.contains("good") && !message.contains("line 1:") && !message.contains("line 2:"), message);
    }

    private void write(String jar, String locale, String content) throws IOException {
        Path file = this.folder.resolve(jar).resolve("lang").resolve(locale + ".yml");
        Files.createDirectories(file.getParent());
        Files.writeString(file, content);
    }

    private JarMessages read(String... locales) throws IOException {
        return this.read(List.of("lang"), locales);
    }

    private JarMessages read(List<String> folders, String... locales) throws IOException {
        URL[] jars = {this.folder.resolve("mod").toUri().toURL(), this.folder.resolve("library").toUri().toURL()};
        try (URLClassLoader loader = new URLClassLoader(jars, null)) {
            return JarMessages.read(loader, folders, locales);
        }
    }
}
