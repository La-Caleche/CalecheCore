# CalècheCore

What the servers of La Calèche stand on, whatever they run: Fabric, Paper or Velocity. Nothing here knows Minecraft.

| Module                             | What it gives                                                          | Needs                        |
|------------------------------------|------------------------------------------------------------------------|------------------------------|
| [`core`](core/README.md)           | modules that start and stop, events, tasks, options, messages, settings | slf4j, configurate          |
| `core-serial`                      | the text of a packet, from a record and back                           | jackson                      |
| [`core-redis`](core-redis/README.md) | packets between the servers                                          | `core`, `core-serial`, jedis |
| [`core-sql`](core-sql/README.md)   | MySQL, and Morph, which reads and writes its rows as objects           | `core`, the MySQL driver     |

A server takes the ones it needs. On a Minecraft server, take [Pipe](https://gitlab.lacaleche.cc/minecraft/libs/pipe)
instead: it brings all four, and what a server does with them.

```kotlin
dependencies {
    implementation("fr.lacaleche.core:core:3.0.0")
}
```

Core 3 starts without MySQL and without Redis. It reads the same `caleche.yml`, writes the same bytes to Redis and uses
the same tables as Core 2, so servers on both can run side by side.

## Working on it

Java 25. `./gradlew build` runs the tests: they need no MySQL nor Redis.

To try a change in Pipe or in a mod before it is published, write the path of this folder in the file `.local-builds` of
the other repository, one path a line. Git ignores that file.
