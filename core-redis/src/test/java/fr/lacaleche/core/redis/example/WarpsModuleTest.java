package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.EventBus;
import fr.lacaleche.core.module.Modules;
import fr.lacaleche.core.option.FileOptionStore;
import fr.lacaleche.core.option.OptionRegistry;
import fr.lacaleche.core.redis.Redis;
import fr.lacaleche.core.redis.transport.MemoryNetwork;
import fr.lacaleche.core.task.TaskRunner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The example of the README does what the README says. */
class WarpsModuleTest {

    private static final String EVERY_SERVER = "nymbis";

    @TempDir
    private Path folder;

    private final MemoryNetwork network = new MemoryNetwork();
    private final Redis lobby = new Redis(this.network.join(), "lobby-1", new DebugMode(false));
    private final Redis build = new Redis(this.network.join(), "build-1", new DebugMode(false));
    private final List<String> screen = new ArrayList<>();
    private Runnable tick;
    private TaskRunner tasks;
    private Modules modules;
    private WarpsModule warps;

    @BeforeEach
    void startTheModuleOnBuild() {
        this.tasks = TaskRunner.start(work -> {
            this.tick = work;
            return () -> { };
        }, Duration.ZERO);
        this.build.subscribe(EVERY_SERVER);
        this.warps = new WarpsModule(this.build, EVERY_SERVER);
        this.modules = new Modules(new EventBus(), this.tasks, new OptionRegistry(FileOptionStore.open(this.folder.resolve("options.yml"), Runnable::run)));
        this.modules.add("warps", this.warps);
        this.modules.startAll();
    }

    @AfterEach
    void stop() {
        this.modules.stopAll();
        this.tasks.close();
    }

    @Test
    void saysWhereAWarpOfAnotherServerIs() {
        this.warps.move("spawn", new WarpPlace("nymbis", 0, 64, 0));
        this.tick.run();

        this.find("spawn");
        this.find("shop");

        assertEquals(List.of("spawn is in nymbis", "No warp is named shop"), this.screen);
    }

    @Test
    void hearsNothingOnceTheModuleIsStopped() {
        this.modules.stop("warps");
        this.warps.move("spawn", new WarpPlace("nymbis", 0, 64, 0));
        this.tick.run();
        this.modules.start("warps");

        this.find("spawn");

        assertEquals(List.of("No warp is named spawn"), this.screen);
    }

    /** One tick for the server that is asked, one for the player. */
    private void find(String warp) {
        new WarpCommand(this.lobby, this.tasks).find("build-1", warp, this.screen::add);
        this.tick.run();
        this.tick.run();
    }
}
