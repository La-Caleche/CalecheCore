package fr.lacaleche.core.settings;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettingsFileTest {

    @TempDir
    private Path folder;

    @Test
    void readsEveryKeyOfTheExample() {
        CalecheSettings settings = SettingsFile.read(Path.of("src/test/resources/caleche.example.yml"), CalecheSettings::read);

        assertEquals(new CalecheSettings("build", "build-1", false,
                new SqlSettings("localhost", 3306, "caleche", "caleche", new Secret("an-invented-password")),
                new RedisSettings("localhost", 6379, 300, new Secret("another-invented-password"), 0, "nymbis")), settings);
    }

    @Test
    void readsAFileOfTodayWithTheKeysNobodyReadsAnyMore() throws IOException {
        CalecheSettings settings = this.read("""
                appName: 42
                host: "lobby"
                dev: "true"
                logPackage: true
                sentryDsn: https://key@sentry.example/1
                server:
                  icon: GRASS_BLOCK
                sql:
                  host: db
                  port: "3307"
                  database: caleche
                  username: root
                redis:
                  mainChannel: nymbis
                """);

        assertEquals(new CalecheSettings("42", "lobby", true,
                new SqlSettings("db", 3307, "caleche", "root", new Secret("")),
                new RedisSettings("localhost", 6379, 300, new Secret(""), 0, "nymbis")), settings);
    }

    @Test
    void takesAKeyWithNothingAfterItForAKeyThatIsAbsent() throws IOException {
        CalecheSettings settings = this.read("""
                appName: build
                host: build-1
                sql:
                redis:
                  port:
                  pass:
                """);

        assertNull(settings.sql());
        assertEquals(new RedisSettings("localhost", 6379, 300, new Secret(""), 0, "nymbis"), settings.redis());

        SettingsException refused = assertThrows(SettingsException.class, () -> this.read("appName:\nhost: build-1\n"));
        assertEquals(List.of("appName: missing. Write it, as in 'appName: build'"), refused.mistakes());
    }

    @Test
    void takesABlankTextForAKeyThatIsAbsent() throws IOException {
        SettingsException refused = assertThrows(SettingsException.class, () -> this.read("appName: \"\"\nhost: \"  \"\n"));
        assertEquals(List.of("appName: missing. Write it, as in 'appName: build'", "host: missing. Write it, as in 'host: build-1'"), refused.mistakes());

        CalecheSettings settings = this.read("appName: build\nhost: build-1\nredis:\n  ip: \"\"\n  port: \"\"\n  mainChannel: \" \"\n  pass: \"\"\n");
        assertEquals(new RedisSettings("localhost", 6379, 300, new Secret(""), 0, "nymbis"), settings.redis());
    }

    @Test
    void hasNoRecordForASectionThatIsAbsent() throws IOException {
        CalecheSettings settings = this.read("appName: build\nhost: build-1\n");

        assertNull(settings.sql());
        assertNull(settings.redis());
        assertFalse(settings.dev());
    }

    @Test
    void readsTheSectionsAServerAdds() throws IOException {
        Files.writeString(this.file(), "appName: build\nhost: build-1\nserver:\n  icon: BRICKS\n");

        assertEquals(new BuildSettings("build-1", "BRICKS", 20), SettingsFile.read(this.file(), BuildSettings::read));
    }

    @Test
    void tellsEveryMistakeAtOnceWithItsPathAndWhatToWrite() {
        SettingsException refused = assertThrows(SettingsException.class, () -> this.read("""
                appName:
                  name: build
                dev: perhaps
                sql:
                  host: db
                  port: three
                  database: caleche
                redis: localhost
                """));

        assertEquals(List.of(
                "appName: a single value is expected. Write it on the same line, as in 'appName: build'",
                "host: missing. Write it, as in 'host: build-1'",
                "dev: 'perhaps' is neither true nor false. Write 'dev: true' or 'dev: false'",
                "sql.port: 'three' is not a whole number. Write one, as in 'port: 3306'",
                "sql.username: missing. Write it, as in 'username: caleche'",
                "redis: a section is expected. Write its keys below it, two spaces to the right, or take it away"
        ), refused.mistakes());
        assertTrue(refused.getMessage().contains(this.file().toString()), refused.getMessage());
        refused.mistakes().forEach(mistake -> assertTrue(refused.getMessage().contains(mistake), refused.getMessage()));
    }

    @Test
    void saysThatTheFileIsMissing() {
        SettingsException refused = assertThrows(SettingsException.class, () -> SettingsFile.read(this.file(), CalecheSettings::read));

        assertTrue(refused.getMessage().contains(this.file().toString()), refused.getMessage());
        assertTrue(refused.getMessage().contains("no such file"), refused.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "# nothing yet\n"})
    void asksForTheKeysOfAnEmptyFile(String content) {
        SettingsException refused = assertThrows(SettingsException.class, () -> this.read(content));

        assertEquals(2, refused.mistakes().size(), refused.getMessage());
    }

    @Test
    void refusesAFileWithoutKeys() {
        SettingsException refused = assertThrows(SettingsException.class, () -> this.read("only a sentence"));

        assertTrue(refused.getMessage().contains("no keys in it"), refused.getMessage());
    }

    @Test
    void tellsTheLineThatIsNotYaml() {
        SettingsException refused = assertThrows(SettingsException.class, () -> this.read("appName: build\nhost: build: 1\n"));

        assertTrue(refused.getMessage().contains("line 2: this is not YAML"), refused.getMessage());
    }

    @Test
    void refusesAFileThatIsNotInUtf8() throws IOException {
        Files.write(this.file(), "appName: bâtir\n".getBytes(StandardCharsets.ISO_8859_1));

        SettingsException refused = assertThrows(SettingsException.class, () -> SettingsFile.read(this.file(), CalecheSettings::read));

        assertTrue(refused.getMessage().contains("UTF-8"), refused.getMessage());
    }

    @Test
    void neverShowsAPasswordWhenTheSettingsArePrinted() {
        String printed = SettingsFile.read(Path.of("src/test/resources/caleche.example.yml"), CalecheSettings::read).toString();

        assertFalse(printed.contains("invented"), printed);
        assertTrue(printed.contains("build-1"), printed);
    }

    /** Each of these files is wrong at its password, or next to it. */
    @ParameterizedTest
    @ValueSource(strings = {
            "appName: build\nhost: build-1\nsql:\n  password: [hunter2, hunter2]\n",
            "appName: build\nhost: build-1\nsql:\n  password:\n    hunter2: hunter2\n",
            "appName: build\nhost: build-1\nsql:\n  port: x\n  password: hunter2\n",
            "appName: build\nhost: build-1\nsql:\n  password: @hunter2\n",
            "appName: build\nhost: build-1\nsql:\n  password: hunter2: hunter2\n",
            "appName: build\nhost: build-1\nsql:\n  password: \"hunter2\n",
            "appName: build\nhost: build-1\nsql:\n  password: hunter2\n port: 3306\n",
            "appName: build\nhost: build-1\nredis:\n  pass: 'hunter2''\n",
            "appName: build\nhost: build-1\nredis:\n  pass: hunter2\n  port: {\n"
    })
    void neverShowsAPasswordInAMistake(String content) {
        SettingsException refused = assertThrows(SettingsException.class, () -> this.read(content));

        StringWriter trace = new StringWriter();
        refused.printStackTrace(new PrintWriter(trace, true));
        assertFalse(trace.toString().contains("hunter2"), trace.toString());
    }

    private CalecheSettings read(String content) throws IOException {
        Files.writeString(this.file(), content);
        return SettingsFile.read(this.file(), CalecheSettings::read);
    }

    private Path file() {
        return this.folder.resolve("caleche.yml");
    }

    private record BuildSettings(String host, String icon, int maxPlayers) {

        private static BuildSettings read(SettingsReader reader) {
            CalecheSettings settings = CalecheSettings.read(reader);
            BuildSettings server = reader.section("server", section ->
                    new BuildSettings(settings.host(), section.text("icon", "COMMAND_BLOCK"), section.number("maxPlayers", 20)));
            return server == null ? new BuildSettings(settings.host(), "COMMAND_BLOCK", 20) : server;
        }
    }
}
