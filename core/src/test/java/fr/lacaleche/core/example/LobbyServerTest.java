package fr.lacaleche.core.example;

import fr.lacaleche.core.event.EventBus;
import fr.lacaleche.core.module.ModuleState;
import fr.lacaleche.core.option.FileOptionStore;
import fr.lacaleche.core.option.Option;
import fr.lacaleche.core.option.OptionRegistry;
import fr.lacaleche.core.testing.FakeMainThread;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The example of the README does what the README says. */
class LobbyServerTest {

    private static final int TEN_SECONDS = 200;

    @TempDir
    private Path folder;

    private final FakeMainThread mainThread = new FakeMainThread();
    private final EventBus events = new EventBus();
    private final List<String> screen = new ArrayList<>();
    private LobbyServer server;

    @BeforeEach
    void startTheServer() throws IOException {
        Files.copy(Path.of("src/test/resources/caleche.example.yml"), this.folder.resolve("caleche.yml"));
        this.server = this.start();
    }

    @AfterEach
    void stopTheServer() {
        this.server.close();
    }

    @Test
    void greetsAndHelpsInTheLanguageOfThePlayerOrElseInFrench() {
        this.events.call(new PlayerJoined("Ada", "en"));
        this.mainThread.tick(TEN_SECONDS);

        assertEquals(List.of("+ build-1", "Ada < Welcome, Ada!", "Ada < Une question, Ada ? Tapez /aide."), this.screen);
    }

    @Test
    void forgetsTheHelpOfAModuleThatStops() {
        this.events.call(new PlayerJoined("Ada", "fr"));
        this.server.modules().stop("welcome");
        this.mainThread.tick(TEN_SECONDS);
        this.events.call(new PlayerJoined("Alan", "fr"));

        assertEquals(List.of("+ build-1", "Ada < Bienvenue Ada !"), this.screen);
        assertEquals(ModuleState.STARTED, this.server.modules().find("banner").orElseThrow().state());
    }

    @Test
    void remembersAtTheNextStartWhatStaffChanged() throws IOException {
        this.server.close();
        assertEquals(List.of("+ build-1", "- build-1"), this.screen);

        Files.writeString(this.folder.resolve("options.yml"), "WELCOME_HELP: false\n");
        this.server = this.start();
        this.screen.clear();
        this.events.call(new PlayerJoined("Ada", "fr"));
        this.mainThread.tick(TEN_SECONDS);

        assertEquals(List.of("Ada < Bienvenue Ada !"), this.screen);
    }

    @Test
    void changesAnOptionFromACommand() {
        OptionRegistry options = new OptionRegistry(FileOptionStore.open(this.folder.resolve("options.yml"), Runnable::run));
        Option<Boolean> helps = options.everywhere().flag("WELCOME_HELP", true);
        OptionCommand command = new OptionCommand(options);

        assertEquals("WELCOME_HELP is now false", command.change("welcome_help", "false"));
        assertEquals(false, helps.value());
        assertEquals("No option is named HELP", command.change("HELP", "false"));
        assertTrue(command.change("WELCOME_HELP", "maybe").contains("maybe"));
        assertEquals(false, helps.value());
    }

    private LobbyServer start() {
        return new LobbyServer(this.folder, this.mainThread, this.events, new Screen() {
            @Override
            public void say(String player, String text) {
                LobbyServerTest.this.screen.add(player + " < " + text);
            }

            @Override
            public AutoCloseable showBanner(String text) {
                LobbyServerTest.this.screen.add("+ " + text);
                return () -> LobbyServerTest.this.screen.add("- " + text);
            }
        });
    }
}
