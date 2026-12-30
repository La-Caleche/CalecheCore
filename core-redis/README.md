# core-redis

What the servers say to each other, through Redis. A packet is a record. It goes to a channel, and every server that listens
to this channel receives it, the one that sent it too. The texts are those of Core 2, byte for byte: servers of both versions
talk to each other.

A server listens to two channels: the one named after its `host`, to be spoken to alone, and `mainChannel`, which every server
hears. `redis.subscribe("another")` adds one.

## Connecting

The entry class makes the `Redis` and gives it to the modules that need it. It closes it after them, so that they can still say
goodbye.

```java
public WarpServer(CalecheSettings settings, DebugMode debug, TaskRunner tasks, OptionRegistry options) {
    this.redis = Redis.connect(settings.redis(), settings.appName(), settings.host(), debug);
    this.tasks = tasks;
    this.modules = new Modules(new EventBus(), tasks, options);
    this.modules.add("warps", new WarpsModule(this.redis, settings.redis().mainChannel()));
    this.modules.startAll();
}
```

`settings.redis()` is null when `caleche.yml` has no `redis` section. A Redis that is out of reach is not a failure: the server
starts, a warning says it, and the connection comes back by itself. What is sent meanwhile is lost, and so is what waited more
than 5 seconds for a Redis that hangs.

With `dev: true` and `debug.set(true)`, the console tells each packet that comes or goes, by its name and its channel, and
whether somebody reads it here. It never shows what a packet holds. Otherwise these lines are at DEBUG.

## A module that hears a packet, and answers a request

With Pipe, `PipeModule` has `redis()` and `listen(listener)`, and its readme shows one. In Core alone:

```java
public final class WarpsModule implements Module {

    private final Redis redis;
    private final String everyServer;
    private final Map<String, WarpPlace> places = new HashMap<>();
    private Tasks tasks;

    public WarpsModule(Redis redis, String everyServer) {
        this.redis = redis;
        this.everyServer = everyServer;
    }

    @Override
    public void start(ModuleScope scope) {
        this.tasks = scope.tasks();
        scope.own(this.redis.add(new WarpListener(this)));
    }

    /** Every server hears it, this one too: the place changes there and here in the same way. */
    public void move(String warp, WarpPlace place) {
        this.redis.publish(this.everyServer, new WarpMoved(warp, place));
    }

    Tasks tasks() {
        return this.tasks;
    }

    void put(String warp, WarpPlace place) {
        this.places.put(warp, place);
    }

    /** @return null when no warp has this name */
    WarpPlace find(String warp) {
        return this.places.get(warp);
    }
}
```

```java
public final class WarpListener {

    private final WarpsModule module;

    public WarpListener(WarpsModule module) {
        this.module = module;
    }

    @PacketReader
    void onMove(Received<WarpMoved> received) {
        this.module.tasks().main().run(() -> this.module.put(received.packet().warp(), received.packet().place()));
    }

    @PacketReader
    void onQuestion(Asked<WarpPlace, WhereIsWarp> asked) {
        this.module.tasks().main().run(() -> this.answer(asked));
    }

    private void answer(Asked<WarpPlace, WhereIsWarp> asked) {
        WarpPlace place = this.module.find(asked.packet().warp());
        if (place == null) asked.reject("No warp is named " + asked.packet().warp());
        else asked.accept(place);
    }
}
```

- `@PacketReader` on each method: it takes a `Received<ThePacket>`, or an `Asked<TheAnswer, ThePacket>` for a request.
  `scope.own(...)` closes the listener with the module. A class with a method that could read nothing is refused as a whole,
  and the message says what to write.
- A handler never runs on the main thread, and nothing else is heard while it runs: what touches the game goes to
  `tasks().main()`, what is long to `tasks().async()`.
- `received.from()` is the host that sent the packet, which is also the channel to speak to it alone.
- A handler that fails is logged with its name, and the next ones run.
- `redis.on(ThePacket.class, handler)` and `redis.onRequest(...)` do the same for a single line.

## Asking

```java
public void find(String server, String warp, Consumer<String> player) {
    this.redis.request(server, new WhereIsWarp(warp)).thenAccept(answer -> this.tasks.main().run(() ->
            player.accept(answer.isAccepted() ? warp + " is in " + answer.value().world() : answer.reason())));
}
```

The answer always comes, and never fails: it is accepted, rejected with the words of the other server, or missing, after 10
seconds of silence or at once when this server stops. It does not come on the main thread either.

## A new packet

```java
@Packet("WhereIsWarpPacket")
@SerialName("fr.lacaleche.core.redis.example.WhereIsWarp")
public record WhereIsWarp(String warp) implements Request<WarpPlace> {
}
```

- `@Packet` is the name the handlers go by. `@SerialName` is the name of the class in the text, and every record inside has its
  own. Neither changes once a server uses it, even when the class moves. For a packet that Core 2 also reads, `@SerialName` is
  the name of its class there, package included.
- `implements Request<...>` when it waits for an answer, with what the answer holds.
- It can hold a text, an int, a long, a double, a boolean, a UUID, an enum, a record with `@SerialName`, a `List` of these, and a
  `Map<String, Integer>`. Anything else is refused when the listener is added, with what to write, in the answer too.
- No field is named `id`, `uuid`, `from`, `token`, `packetType`, `response` nor `result`: every packet says these itself.
- A field that a server of another version did not send is null, or zero.

Two things are for Core 2 only, when the packet already exists there:

- `blank()` is what the request carries where its answer will be. Core 2 puts something there, as `"none"` in `ConnectPacket`,
  and the text must be the same.
- `@SerialName(value = "...", first = true)` for a class that Core 2 marks `@Serializer(as = ...)`: it writes the name of those
  before the strategy, not after.

To see that a packet reads as Core 2 writes it, compare its text with one that Core 2 wrote: `core-redis/src/test/resources/core-2.0.9`
holds some.

## Working on it

`./gradlew :core-redis:build`. No test needs a Redis: `MemoryNetwork` joins servers in memory, `FakeRedis` answers on this
computer as Redis does. The examples above are in `src/test/java/fr/lacaleche/core/redis/example`: a test checks that this page
still shows them as they are.
