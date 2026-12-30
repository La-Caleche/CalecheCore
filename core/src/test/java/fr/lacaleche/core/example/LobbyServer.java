package fr.lacaleche.core.example;

import fr.lacaleche.core.event.EventBus;
import fr.lacaleche.core.message.JarMessages;
import fr.lacaleche.core.message.Messages;
import fr.lacaleche.core.module.Modules;
import fr.lacaleche.core.option.FileOptionStore;
import fr.lacaleche.core.option.OptionRegistry;
import fr.lacaleche.core.settings.CalecheSettings;
import fr.lacaleche.core.settings.SettingsFile;
import fr.lacaleche.core.task.MainThread;
import fr.lacaleche.core.task.TaskRunner;

import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

public final class LobbyServer implements AutoCloseable {

    private final TaskRunner tasks;
    private final Modules modules;

    public LobbyServer(Path folder, MainThread mainThread, EventBus events, Screen screen) {
        CalecheSettings settings = SettingsFile.read(folder.resolve("caleche.yml"), CalecheSettings::read);
        Messages messages = new Messages("fr", List.of(JarMessages.read(LobbyServer.class.getClassLoader(), "fr", "en")));

        this.tasks = TaskRunner.start(mainThread, Duration.ofSeconds(10));
        OptionRegistry options = new OptionRegistry(FileOptionStore.open(folder.resolve("options.yml"), this.tasks.async()::run));
        this.modules = new Modules(events, this.tasks, options);
        this.modules.add("banner", new BannerModule(screen, settings.host())).locked();
        this.modules.add("welcome", new WelcomeModule(screen, messages)).needs("banner");
        this.modules.startAll();
    }

    /** For the command that lists the modules, stops them and starts them again. */
    public Modules modules() {
        return this.modules;
    }

    @Override
    public void close() {
        this.modules.stopAll();
        this.tasks.close();
    }
}
