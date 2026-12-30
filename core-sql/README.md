# core-sql

MySQL, and Morph, which reads and writes its rows as objects.

## Open

```java
DebugMode debug = new DebugMode(settings.dev());
Database database = new Database(settings.sql(), server::isMainThread, debug);
if (!database.open()) throw new IllegalStateException("No database, no server");
```

`settings` is core's `CalecheSettings`: the section `sql` of `caleche.yml`. `open()` answers false when MySQL cannot be
reached, or accepts and then says nothing for 5 seconds, and the logs say why. `database.close()` when the server stops:
it is for good. It waits for the query in progress, 10 seconds at most, then cuts it. The connection is replaced every
five minutes: a query that still runs on an old one is cut at once.

Each query holds its thread until MySQL answers, however long it takes. Make them off the main thread: an insert, a save
or a delete made on it is a warning in the logs, a read says nothing.

With `dev: true`, each query is on the console, with its table, its time and its values:
`warps, 1.4 ms: SELECT * FROM warps WHERE host = ? [build-1]`. What is long is cut, and `debug.set(true)` shows it whole, with
the connections that open and close. A production server writes them at DEBUG, which stays out of its console: a value can be
private. A query written by hand on `database.connection()` is shown when it goes through `database.queries().send(...)`.

## A model

```java
@Entity("warps")
public class Warp extends SqlModel {

    @Property
    private String name;

    @Property
    private LocalDateTime openedAt;

    @BelongsTo(column = "owner_id")
    private Owner owner;

    public Warp(String name, Owner owner) {
        this.name = name;
        this.owner = owner;
    }

    public void setName(String name) {
        this.name = name;
        this.save();
    }
}
```

- `id`, `created_at` and `updated_at` come from `SqlModel`: the table needs them, do not declare them.
- A column is the field's name in snake case, `opened_at` here, or the `column` of the annotation.
- A date is a `TIMESTAMP`. A `DATETIME` is read as null, without a word, and the next save empties it.
- A model that is read is made without its constructor, and its fields are not initialised: a field written
  `= new ArrayList<>()` is null there. Set it in `loaded()`.

`@HasMany` fills a `List` with the models that point at this one, and `@HasOne` a field with a single one. In `Owner`:

```java
@HasMany(clazz = Warp.class, field = "owner_id")
private List<Warp> warps;
```

## Write

```java
Warp warp = database.insert(new Warp("spawn", owner));
warp.setName("lobby");
warp.delete();
```

A model knows its database from `insert` on, or because it was read there. `save()` writes only when a field changed,
and then every column. A `@BelongsTo` set to null is not written: its column keeps the old id.

When a column of a row cannot be read, the logs say which parser failed, and the model is given with what was read. It can
be deleted, but `save()` throws: it would empty the columns that are missing. A `refresh()` that reads it whole ends that,
and a new search reads the row again if this reading was the first one. A model that saves itself in `loaded()` then throws there, and ends the whole search.

Insert, save and delete also write a row in the table `logs`, unless the model's `@Entity` says `logLocked = true`.

## Read

```java
Warp warp = database.filter(Warp.class)
        .cache(cached -> cached.getId() == id)
        .sql(sql -> sql.where(new Where("id", id)))
        .getOne();

Warp spawn = database.filter(Warp.class)
        .cache(warp -> warp.getName().equals("spawn"))
        .sql(sql -> sql.where("name", "spawn"))
        .getOne();

List<Warp> latest = database.filter(Warp.class)
        .sql(sql -> sql.orderBy("opened_at", Order.Direction.DESC).limit(5))
        .getAll()
        .toList();
```

- What is read stays in the cache. With `cache(...)`, MySQL is not asked as soon as one model there fits: `getAll()` can
  then miss the others. Write the same condition in `cache` and in `sql`; without `cache`, the table is always read.
- `getOne()` is null when there is none, or what `def` gives.
- Models come in no order: here `latest` has the right five, to sort again.
- The way of a read: `database.filter` makes a `ModelFilter`, which asks the `Datastore`, which runs a `SelectQuery`;
  its builder writes the text, and the parsers fill the models.
- Names such as `expire`, `def` and `waitBeforeSave` are kept because today's mods use them.

A query of your own, which gives rows and not models, as `JoinTable` does:

```java
List<String> names = new ArrayList<>();
try (SelectQueryBuilder<Object> query = new SelectQueryBuilder<>(new SimpleQuery<>(database.datastore()))) {
    ResultSet rows = query.select("name").from("warps").where(new Where("owner_id", owner.getId())).execute();
    while (rows.next()) names.add(rows.getString("name"));
}
```

## Follow the changes

```java
Subscription subscription = database.onChange(change -> {
    if (change.model() instanceof Warp warp) map.update(change.kind(), warp);
});
```

It hears what this server writes, once it is written, on the thread that wrote it. `subscription.close()` ends it.
It also hears what it writes itself, and the rows of `logs`: one that writes at each change never ends.

## On a platform

These two are for the entry class of the server, before it opens the database. Never for a module, which stops and starts
again: nothing takes them back.

- `database.matches().registerMatch(AbstractRank.class, PaperRank.class)`: a field that belongs to an `AbstractRank` is
  read as a `PaperRank`. A search asks for the class itself: `database.filter(database.matches().match(AbstractRank.class))`.
- `database.addParser(new LocationParser(), 5)`: an annotation of your own, by a class that extends `AbstractParser`, or
  `BlobParser` for an object kept in a `BLOB`.

The tests compare every query with what Core 2.0.9 sent, recorded in `src/test/resources/core-2.0.9`.
