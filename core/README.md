# core

What every server of La Calèche is made of: modules that start and stop, and what they need to live: events, tasks,
options, messages, settings. Nothing here talks to Minecraft, MySQL nor Redis: `core-sql` and `core-redis` do, and Pipe.

## A server

Its entry class makes the objects, in order, and gives each what it needs. There is nothing to look for elsewhere:
no global object, no class found by itself.

```java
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
```

- Modules start in the order they are added, and stop in the other.
- One that fails is logged, keeps its reason, and the server goes on without it and without those that need it.
- `locked()` stops only with the server: `modules.stop("banner")` refuses.
- The platform gives `MainThread`, a thread that ticks twenty times a second, and calls the events, as in
  `events.call(new PlayerJoined("Ada", "fr"))`. Pipe does both, for each platform.

## A module

On a Minecraft server, extend `PipeModule` of Pipe rather than this `Module`: it carries the scope, and gives the database and
Redis too. Its readme shows one.

```java
public final class WelcomeModule implements Module {

    private final Screen screen;
    private final Messages messages;
    private Option<Boolean> helps;
    private Tasks tasks;

    public WelcomeModule(Screen screen, Messages messages) {
        this.screen = screen;
        this.messages = messages;
    }

    @Override
    public void start(ModuleScope scope) {
        this.helps = scope.options().flag("WELCOME_HELP", true);
        this.tasks = scope.tasks();
        scope.events().add(new PlayerListener(this));
    }

    boolean helps() {
        return this.helps.value();
    }

    Tasks tasks() {
        return this.tasks;
    }

    void say(PlayerJoined joined, String key) {
        this.screen.say(joined.name(), this.messages.text(joined.locale(), key, Map.of("player", joined.name())));
    }
}
```

One class for what it listens to, which receives the module and asks it for the rest:

```java
public final class PlayerListener {

    private static final int TEN_SECONDS = 10 * 20;

    private final WelcomeModule module;

    public PlayerListener(WelcomeModule module) {
        this.module = module;
    }

    @CoreEventHandler
    void onJoin(PlayerJoined event) {
        this.module.say(event, "welcome.hello");
        if (this.module.helps()) this.module.tasks().main().later(TEN_SECONDS, () -> this.module.say(event, "welcome.help"));
    }
}
```

What it opens through the `scope` is closed when it stops, so it has nothing to clean:

| | |
|---|---|
| `scope.events()` | `add(listener)`: each `@CoreEventHandler` method hears the class it takes, not its children, on the thread that calls the event. `on(Type.class, handler)` for a single line |
| `scope.tasks()` | `main()`, or `async()` for what is long, then `run`, `later(ticks)`, `every(ticks)` |
| `scope.options()` | `flag`, `number`, `text`, `choice`, for this server; the same after `everywhere()`, for all of them |
| `scope.own(closeable)` | anything else that closes: a file, a window, a set of commands. It gives it back |

A listener with a method that could not hear anything is refused as a whole, and the message says what to write.
`@CoreEventHandler(priority = EventPriority.HIGH)` when the order matters. Two methods of one class for the same event, with
the same priority, run in no promised order.

All of them but options give something to close, to stop earlier than the module. `stop()` is only for a last word, while
everything is still open.

One thing outlives a module: work that has begun on `async()` goes to its end, and nothing waits for it, for the game would
freeze. It hands its result to `scope.tasks().main().run(...)`, which does nothing once the module is stopped.

A command lists the modules with `modules.all()`, and calls `start`, `stop` or `restart` by name on the main thread.
Stopping one stops first those that need it; restarting it brings them back.

A locked module that must read something again, as ranks that staff changed by hand, implements `Reloadable`: its
`reload()` reads beside the main thread, and what it held serves until the new is whole. The command finds it with
`module.reloadable()`.

## An option

A value staff change in game. `helps.value()` is always the last one, and `helps.onChange(...)` tells a new one.

**A change holds after a restart.** With Core 2 it was in memory only, and each start went back to the default. It is now
kept in `options.yml` here, in the database with `core-sql`. A name is unique on a server, whatever its case, and what was
kept goes by it: an option that is renamed starts again from its default.

A command finds an option in the `OptionRegistry` of the entry class, by its name. `setText` refuses what does not fit, and
its message says what to write:

```java
public String change(String name, String typed) {
    Option<?> option = this.options.find(name).orElse(null);
    if (option == null) return "No option is named " + name;

    try {
        option.setText(typed);
        return option.name() + " is now " + option.text();
    } catch (IllegalArgumentException refused) {
        return refused.getMessage();
    }
}
```

`scope.options().everywhere().flag(...)` opens one that holds on every server that shares the database.

## A message

A line in `lang/fr.yml` and in `lang/en.yml`, in the resources of the jar:

```yaml
welcome.hello: "Bienvenue #{player} !"
welcome.help: "Une question, #{player} ? Tapez /aide."
```

Always between quotes: YAML takes ` #` for a comment. A text that is missing in a language is shown in the default one, then
its key is shown, and logged once. Arguments go in as they are: whoever turns the text into colours protects what players typed.

A library packed in the jar of a plugin keeps its files elsewhere, or one would take the place of the other:
`JarMessages.read(loader, List.of("lang", "lang/pipe"), "fr", "en")` reads both folders, the first one first.

## The settings

`caleche.yml`, read once at the start. Every mistake is told at once, with its key and what to write. `sql` and `redis`
can be left out: `settings.sql()` is then null. A password shows as `***` wherever the settings are printed.

```yaml
# What this server is, and its own name among the others.
appName: build
host: build-1
# true on a developer's computer only: the console then shows the queries.
dev: false

# Without this section, the server keeps its options in a file and its texts are those of the jar.
sql:
  host: localhost
  port: 3306
  database: caleche
  username: caleche
  password: "an-invented-password"

# Without this section, the server does not talk to the others.
redis:
  ip: localhost
  port: 6379
  timeout: 300
  pass: "another-invented-password"
  database: 0
  mainChannel: nymbis
```

`new DebugMode(settings.dev())` holds what the server shows to who develops it. The entry class makes one and gives it to the
database and to Redis. Switched on with `set(true)`, while the server runs, it shows the details too: the packets, the
connections, long values in full. On a production server it shows nothing more.

A server that has keys of its own writes a record with a `read(SettingsReader)` method, as `CalecheSettings` does, and
gives it to `SettingsFile.read`.

## Working on it

`./gradlew :core:build`. The examples above are in `src/test/java/fr/lacaleche/core/example`: a test runs them, and
another checks that this page still shows them as they are.
