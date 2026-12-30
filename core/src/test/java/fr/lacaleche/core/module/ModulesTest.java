package fr.lacaleche.core.module;

import fr.lacaleche.core.event.EventBus;
import fr.lacaleche.core.option.FileOptionStore;
import fr.lacaleche.core.option.Option;
import fr.lacaleche.core.option.OptionRegistry;
import fr.lacaleche.core.task.TaskRunner;
import fr.lacaleche.core.testing.CapturedLogs;
import fr.lacaleche.core.testing.FakeMainThread;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModulesTest {

    @TempDir
    private Path folder;

    private final FakeMainThread mainThread = new FakeMainThread();
    private final EventBus events = new EventBus();
    private final TaskRunner tasks = TaskRunner.start(this.mainThread, Duration.ZERO);
    private final List<String> seen = new ArrayList<>();
    private OptionRegistry options;
    private Modules modules;

    @BeforeEach
    void makeTheServer() {
        this.options = new OptionRegistry(FileOptionStore.open(this.folder.resolve("options.yml"), Runnable::run));
        this.modules = new Modules(this.events, this.tasks, this.options);
    }

    @AfterEach
    void closeTheTasks() {
        this.tasks.close();
    }

    @Test
    void leavesNothingBehindOnceStoppedAndWorksOnceStartedAgain() {
        Option<Boolean> shared = this.options.flag("SHARED", false);
        List<Option<Boolean>> opened = new ArrayList<>();
        this.modules.add("blocks", scope -> {
            Option<Boolean> physics = scope.options().flag("BLOCK_PHYSICS", false);
            opened.add(physics);
            physics.onChange(value -> this.seen.add("own option " + value));
            scope.own(shared.onChange(value -> this.seen.add("shared option " + value)));
            scope.events().on(Joined.class, joined -> this.seen.add("event"));
            scope.tasks().main().every(1, () -> this.seen.add("task"));
            scope.tasks().main().later(3, () -> this.seen.add("late task"));
            scope.own(() -> this.seen.add("closed"));
        });

        this.modules.startAll();
        opened.getFirst().set(true);
        this.useEverything(shared);
        assertEquals(List.of("own option true", "event", "task", "shared option true"), this.seen);

        this.seen.clear();
        this.modules.stop("blocks");
        this.useEverything(shared);
        this.mainThread.tick(5);
        assertEquals(List.of("closed"), this.seen);
        assertEquals(List.of(shared), this.options.all());
        assertThrows(IllegalStateException.class, () -> opened.getFirst().set(false));

        this.seen.clear();
        this.modules.start("blocks");
        this.useEverything(shared);
        assertEquals(List.of("event", "task", "shared option true"), this.seen);
        assertEquals(true, opened.getLast().value());
    }

    @Test
    void goesOnWithoutAModuleThatFailsAndKeepsItsReason() {
        this.modules.add("broken", scope -> {
            scope.events().on(Joined.class, joined -> this.seen.add("event of broken"));
            scope.tasks().main().every(1, () -> this.seen.add("task of broken"));
            scope.options().flag("BLOCK_PHYSICS", false);
            scope.own(() -> this.seen.add("broken closed"));
            throw new IOException("the disk is full");
        });
        this.modules.add("without_a_library", scope -> {
            throw new NoClassDefFoundError("com/example/Library");
        });
        this.modules.add("warps", scope -> this.seen.add("warps started"));

        try (CapturedLogs logs = new CapturedLogs()) {
            this.modules.startAll();
            assertEquals(1, logs.linesWith("Module broken did not start"));
        }
        this.events.call(new Joined());
        this.mainThread.tick();

        assertEquals(List.of("broken closed", "warps started"), this.seen);
        assertEquals(List.of(), this.options.all());
        assertFailed("broken", "IOException: the disk is full");
        assertFailed("without_a_library", "NoClassDefFoundError: com/example/Library");
        assertEquals(ModuleState.STARTED, this.entry("warps").state());
        assertEquals("", this.entry("warps").reason());
    }

    @Test
    void startsAgainAModuleThatFailed() {
        List<Integer> attempts = new ArrayList<>();
        this.modules.add("flaky", scope -> {
            attempts.add(attempts.size());
            if (attempts.size() == 1) throw new IOException();
        });

        this.modules.startAll();
        assertFailed("flaky", "IOException");

        this.modules.start("flaky");
        assertEquals(ModuleState.STARTED, this.entry("flaky").state());
        assertEquals("", this.entry("flaky").reason());
    }

    @Test
    void doesNotCallTheStopOfAStartThatFailed() {
        this.modules.add("broken", new Module() {
            @Override
            public void start(ModuleScope scope) throws IOException {
                throw new IOException();
            }

            @Override
            public void stop() {
                ModulesTest.this.seen.add("stop");
            }
        });

        this.modules.startAll();
        this.modules.stopAll();

        assertEquals(List.of(), this.seen);
    }

    @Test
    void startsInTheOrderTheyWereAddedAndStopsInTheOther() {
        this.modules.add("accounts", this.talker("accounts"));
        this.modules.add("warps", this.talker("warps"));
        this.modules.add("chat", this.talker("chat"));

        this.modules.startAll();
        assertEquals(List.of("+accounts", "+warps", "+chat"), this.seen);
        this.seen.clear();
        this.modules.startAll();
        assertEquals(List.of(), this.seen);

        this.modules.stopAll();
        this.modules.stopAll();
        assertEquals(List.of("-chat", "-warps", "-accounts"), this.seen);
    }

    @Test
    void closesWhatAModuleOwnsFromTheLastOnceNothingCallsItAnyMore() {
        this.modules.add("warps", new Module() {
            @Override
            public void start(ModuleScope scope) {
                AutoCloseable file = () -> ModulesTest.this.seen.add("file");
                assertSame(file, scope.own(file));
                scope.own(() -> {
                    throw new IOException("cannot close");
                });
                scope.own(() -> {
                    ModulesTest.this.events.call(new Joined());
                    ModulesTest.this.mainThread.tick();
                    ModulesTest.this.seen.add("view");
                });
                scope.events().on(Joined.class, joined -> ModulesTest.this.seen.add("event"));
                scope.tasks().main().every(1, () -> ModulesTest.this.seen.add("task"));
            }

            @Override
            public void stop() {
                ModulesTest.this.events.call(new Joined());
                throw new IllegalStateException("cannot stop");
            }
        });
        this.modules.add("chat", this.talker("chat"));
        this.modules.startAll();
        this.seen.clear();

        try (CapturedLogs logs = new CapturedLogs()) {
            this.modules.stopAll();

            assertEquals(List.of("-chat", "event", "view", "file"), this.seen);
            assertEquals(ModuleState.STOPPED, this.entry("warps").state());
            assertTrue(logs.text().contains("cannot close") && logs.text().contains("cannot stop"), logs.text());
        }
    }

    @Test
    void goesOnWithoutAModuleThatFailsWithAnError() {
        this.modules.add("first", this.talker("first"));
        this.modules.add("deep", new Module() {
            @Override
            public void start(ModuleScope scope) {
                scope.own(() -> ModulesTest.this.seen.add("deep closed"));
                throw new StackOverflowError();
            }
        });
        this.modules.add("last", this.talker("last"));

        this.modules.startAll();

        assertEquals(List.of("+first", "deep closed", "+last"), this.seen);
        assertFailed("deep", "StackOverflowError");
    }

    @Test
    void stopsTheOthersWhenOneFailsWithAnError() {
        this.modules.add("first", this.talker("first"));
        this.modules.add("deep", new Module() {
            @Override
            public void start(ModuleScope scope) {
                scope.own(() -> ModulesTest.this.seen.add("deep closed"));
                scope.own(() -> {
                    throw new AssertionError("cannot close");
                });
            }

            @Override
            public void stop() {
                throw new StackOverflowError();
            }
        });
        this.modules.startAll();
        this.seen.clear();

        this.modules.stopAll();

        assertEquals(List.of("deep closed", "-first"), this.seen);
        assertEquals(ModuleState.STOPPED, this.entry("deep").state());
    }

    @Test
    void stopsOnceAModuleThatStopsItselfWhileItStops() {
        this.modules.add("warps", new Module() {
            @Override
            public void start(ModuleScope scope) {
                scope.own(() -> {
                    ModulesTest.this.seen.add("view closed");
                    ModulesTest.this.modules.stop("warps");
                });
            }

            @Override
            public void stop() {
                ModulesTest.this.seen.add("-warps");
                ModulesTest.this.modules.stop("warps");
            }
        });
        this.modules.startAll();

        this.modules.stop("warps");

        assertEquals(List.of("-warps", "view closed"), this.seen);
        assertEquals(ModuleState.STOPPED, this.entry("warps").state());
    }

    @Test
    void closesTheRightScopeWhenAModuleIsStartedAgainWhileItStops() {
        List<ModuleScope> scopes = new ArrayList<>();
        this.modules.add("warps", new Module() {
            @Override
            public void start(ModuleScope scope) {
                scopes.add(scope);
                String name = "scope " + scopes.size();
                scope.own(() -> ModulesTest.this.seen.add(name));
            }

            @Override
            public void stop() {
                if (scopes.size() == 1) ModulesTest.this.modules.start("warps");
            }
        });
        this.modules.startAll();

        this.modules.stop("warps");
        assertEquals(List.of("scope 1"), this.seen);
        assertEquals(ModuleState.STARTED, this.entry("warps").state());

        this.modules.stop("warps");
        assertEquals(List.of("scope 1", "scope 2"), this.seen);
    }

    @Test
    void closesAtOnceAndTellsWhatIsOwnedAfterTheStop() {
        List<ModuleScope> scopes = new ArrayList<>();
        this.modules.add("warps", scopes::add);
        this.modules.startAll();
        this.modules.stopAll();

        try (CapturedLogs logs = new CapturedLogs()) {
            scopes.getFirst().own(new NamedFile());

            assertEquals(List.of("file closed"), this.seen);
            assertEquals(1, logs.linesWith("warps is stopped: the NamedFile it has just opened is closed at once"));
        }
    }

    @Test
    void doesNotWaitForWorkThatHasBegunOffTheMainThreadAndForgetsItsResult() throws InterruptedException {
        CountDownLatch begun = new CountDownLatch(1);
        CountDownLatch moduleIsStopped = new CountDownLatch(1);
        CountDownLatch ended = new CountDownLatch(1);
        this.modules.add("warps", scope -> scope.tasks().async().run(() -> {
            begun.countDown();
            try {
                moduleIsStopped.await();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
            scope.tasks().main().run(() -> this.seen.add("result"));
            ended.countDown();
        }));
        this.modules.startAll();
        assertTrue(begun.await(10, TimeUnit.SECONDS));

        this.modules.stop("warps");
        moduleIsStopped.countDown();
        assertTrue(ended.await(10, TimeUnit.SECONDS));
        this.mainThread.tick(2);

        assertEquals(List.of(), this.seen);
    }

    @Test
    void refusesANameThatIsTaken() {
        this.modules.add("warps", this.talker("warps"));

        assertThrows(IllegalArgumentException.class, () -> this.modules.add("Warps", this.talker("other")));
        assertEquals(1, this.modules.all().size());
    }

    @Test
    void doesNotStartAModuleWithoutWhatItNeedsAndSaysWhy() {
        this.modules.add("early", this.talker("early")).needs("accounts");
        this.modules.add("accounts", scope -> {
            throw new IOException("no database");
        });
        this.modules.add("warps", this.talker("warps")).needs("accounts");
        this.modules.add("homes", this.talker("homes")).needs("warps");
        this.modules.add("misspelled", this.talker("misspelled")).needs("acounts");
        this.modules.add("chat", this.talker("chat"));

        this.modules.startAll();

        assertEquals(List.of("+chat"), this.seen);
        assertFailed("early", "it needs accounts, which must be added before it");
        assertFailed("warps", "it needs accounts, which failed: IOException: no database");
        assertFailed("homes", "it needs warps, which failed: it needs accounts, which failed: IOException: no database");
        assertFailed("misspelled",
                "it needs acounts, and no module has this name. There are: early, accounts, warps, homes, misspelled, chat");
    }

    @Test
    void doesNotStartAModuleWhoseNeedIsStopped() {
        this.modules.add("accounts", this.talker("accounts"));
        this.modules.add("warps", this.talker("warps")).needs("accounts");

        this.modules.start("warps");

        assertFailed("warps", "it needs accounts, which is stopped");
    }

    @Test
    void stopsFirstTheModulesThatNeedTheOneItStops() {
        this.addAccountsWarpsHomesAndChat();
        this.modules.startAll();
        this.seen.clear();

        this.modules.stop("accounts");

        assertEquals(List.of("-homes", "-warps", "-accounts"), this.seen);
        assertEquals(Map.of("accounts", ModuleState.STOPPED, "warps", ModuleState.STOPPED,
                "homes", ModuleState.STOPPED, "chat", ModuleState.STARTED), this.states());
    }

    @Test
    void restartsAModuleAndTheOnesItHadToStop() {
        this.addAccountsWarpsHomesAndChat();
        this.modules.startAll();
        this.modules.stop("homes");
        this.seen.clear();

        this.modules.restart("Accounts");

        assertEquals(List.of("-warps", "-accounts", "+accounts", "+warps"), this.seen);
        assertEquals(ModuleState.STOPPED, this.entry("homes").state());
    }

    @Test
    void startsAModuleThatWasStoppedWhenAskedToRestartIt() {
        this.modules.add("chat", this.talker("chat"));

        this.modules.restart("chat");

        assertEquals(List.of("+chat"), this.seen);
    }

    @Test
    void stopsALockedModuleOnlyWithTheServer() {
        this.modules.add("accounts", this.talker("accounts"));
        this.modules.add("tick", this.talker("tick")).needs("accounts").locked();
        this.modules.startAll();
        this.seen.clear();

        assertRefused(() -> this.modules.stop("tick"), "tick is locked: it stops with the server");
        assertRefused(() -> this.modules.restart("tick"), "tick is locked: it stops with the server");
        assertRefused(() -> this.modules.stop("accounts"), "accounts cannot stop: tick needs it, and is locked");
        assertEquals(List.of(), this.seen);
        assertTrue(this.entry("tick").isLocked());

        this.modules.stopAll();
        assertEquals(List.of("-tick", "-accounts"), this.seen);
    }

    @Test
    void givesWhatReloadsALockedModule() {
        Reloadable reloadable = new Reloadable() {
            @Override
            public void start(ModuleScope scope) {
            }

            @Override
            public CompletableFuture<Void> reload() {
                return CompletableFuture.completedFuture(null);
            }
        };

        assertEquals(Optional.of(reloadable), this.modules.add("accounts", reloadable).locked().reloadable());
        assertEquals(Optional.empty(), this.modules.add("chat", scope -> { }).reloadable());
    }

    @Test
    void namesTheModulesWhenAskedForOneItDoesNotHave() {
        this.modules.add("accounts", this.talker("accounts"));
        this.modules.add("warps", this.talker("warps"));

        IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> this.modules.stop("warp"));

        assertEquals("No module is named warp. There are: accounts, warps", refused.getMessage());
    }

    @Test
    void letsAModuleBeStoppedByWhatItListensTo() {
        this.modules.add("warps", scope -> {
            scope.events().on(Joined.class, joined -> this.modules.stop("warps"));
            scope.events().on(Joined.class, joined -> this.seen.add("still there"));
        });
        this.modules.startAll();

        this.events.call(new Joined());

        assertEquals(List.of(), this.seen);
        assertEquals(ModuleState.STOPPED, this.entry("warps").state());
    }

    private void addAccountsWarpsHomesAndChat() {
        this.modules.add("accounts", this.talker("accounts"));
        this.modules.add("chat", this.talker("chat"));
        this.modules.add("warps", this.talker("warps")).needs("accounts");
        this.modules.add("homes", this.talker("homes")).needs("chat", "WARPS");
    }

    private void useEverything(Option<Boolean> shared) {
        this.events.call(new Joined());
        this.mainThread.tick();
        shared.set(!shared.value());
        shared.set(false);
        this.seen.remove("shared option false");
    }

    private Module talker(String name) {
        return new Module() {
            @Override
            public void start(ModuleScope scope) {
                ModulesTest.this.seen.add("+" + name);
            }

            @Override
            public void stop() {
                ModulesTest.this.seen.add("-" + name);
            }
        };
    }

    private ModuleEntry entry(String name) {
        return this.modules.find(name).orElseThrow();
    }

    private Map<String, ModuleState> states() {
        return this.modules.all().stream().collect(Collectors.toMap(ModuleEntry::name, ModuleEntry::state));
    }

    private void assertFailed(String name, String reason) {
        assertEquals(ModuleState.FAILED, this.entry(name).state());
        assertEquals(reason, this.entry(name).reason());
    }

    private static void assertRefused(Runnable action, String message) {
        assertEquals(message, assertThrows(IllegalStateException.class, action::run).getMessage());
    }

    private record Joined() {
    }

    private final class NamedFile implements AutoCloseable {

        @Override
        public void close() {
            ModulesTest.this.seen.add("file closed");
        }
    }
}
