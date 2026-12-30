package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.morph.builder.Insert;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Order;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Selector;
import fr.lacaleche.core.sql.morph.builder.Where;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static fr.lacaleche.core.sql.fixture.FakeMySql.row;

/**
 * What is asked of Morph, once with the published 2.0.9 and once with this module. The program that recorded 2.0.9 is not
 * kept. It was this package with the imports of 2.0.9, and a {@link World} over its {@code SqlDatabaseImpl}: a scenario
 * that changes here needs it written again.
 */
public final class Scenarios {

    private static final Timestamp MADE = Timestamp.valueOf("2024-03-01 10:00:00");
    private static final Timestamp CHANGED = Timestamp.valueOf("2024-03-02 11:30:00");
    private static final String WARP_BY_ID = "SELECT * FROM warps WHERE id = ?";

    private Scenarios() {
    }

    /** One step of a database's life, from an empty cache. */
    @FunctionalInterface
    public interface Scenario {

        void run(World world) throws SQLException;
    }

    public static Map<String, Scenario> all() {
        Map<String, Scenario> scenarios = new LinkedHashMap<>();
        scenarios.put("insert", Scenarios::insert);
        scenarios.put("insert-with-owner", Scenarios::insertWithOwner);
        scenarios.put("insert-fails", Scenarios::insertFails);
        scenarios.put("insert-locked", Scenarios::insertLocked);
        scenarios.put("save-one-field", Scenarios::saveOneField);
        scenarios.put("save-several-fields", Scenarios::saveSeveralFields);
        scenarios.put("save-nothing", Scenarios::saveNothing);
        scenarios.put("save-fails", Scenarios::saveFails);
        scenarios.put("save-later", Scenarios::saveLater);
        scenarios.put("save-cached-before-insert", Scenarios::saveCachedBeforeInsert);
        scenarios.put("insert-or-save", Scenarios::insertOrSave);
        scenarios.put("delete", Scenarios::delete);
        scenarios.put("delete-kept-in-cache", Scenarios::deleteKeptInCache);
        scenarios.put("locked", Scenarios::locked);
        scenarios.put("find-by-id", Scenarios::findById);
        scenarios.put("find-fails", Scenarios::findFails);
        scenarios.put("find-without-a-column", Scenarios::findWithoutAColumn);
        scenarios.put("find-not-valid", Scenarios::findNotValid);
        scenarios.put("find-or-make", Scenarios::findOrMake);
        scenarios.put("find-several", Scenarios::findSeveral);
        scenarios.put("cache-first", Scenarios::cacheFirst);
        scenarios.put("cache-only", Scenarios::cacheOnly);
        scenarios.put("cache-condition-filters-rows", Scenarios::cacheThenRows);
        scenarios.put("save-in-cache", Scenarios::saveInCache);
        scenarios.put("expire", Scenarios::expire);
        scenarios.put("where", Scenarios::where);
        scenarios.put("order-group-limit", Scenarios::orderGroupLimit);
        scenarios.put("count", Scenarios::count);
        scenarios.put("belongs-to", Scenarios::belongsTo);
        scenarios.put("has-many", Scenarios::hasMany);
        scenarios.put("has-many-with-table", Scenarios::hasManyWithTable);
        scenarios.put("has-many-with-table-empty", Scenarios::hasManyWithTableEmpty);
        scenarios.put("has-many-with-table-fails", Scenarios::hasManyWithTableFails);
        scenarios.put("has-many-with-table-of-owned", Scenarios::hasManyWithTableOfOwned);
        scenarios.put("has-one", Scenarios::hasOne);
        scenarios.put("has-one-with-table", Scenarios::hasOneWithTable);
        scenarios.put("matched-class", Scenarios::matchedClass);
        scenarios.put("refresh", Scenarios::refresh);
        scenarios.put("dates", Scenarios::dates);
        scenarios.put("null-values", Scenarios::nullValues);
        scenarios.put("blob", Scenarios::blob);
        scenarios.put("own-select", Scenarios::ownSelect);
        scenarios.put("own-insert", Scenarios::ownInsert);
        scenarios.put("written-query", Scenarios::writtenQuery);
        return scenarios;
    }

    private static Map<String, Object> warp(int id, String name, Object... more) {
        Map<String, Object> row = row("id", id, "name", name, "host", "build-1", "visits", 3, "is_public", true,
                "opened", MADE, "owner_id", null, "created_at", MADE, "updated_at", CHANGED);
        row.putAll(row(more));
        return row;
    }

    private static void insert(World world) {
        world.mysql.answer(WARP_BY_ID, List.of(1), warp(1, "spawn", "opened", null, "visits", 0, "is_public", false));

        Warp warp = new Warp("spawn", "build-1");
        world.database.insert(warp);
        world.show(warp);
        world.showCached(Warp.class);
    }

    private static void insertWithOwner(World world) {
        world.mysql.lastKey(41);
        Owner owner = Scenarios.owner(world);
        world.step("the warp");
        Warp warp = new Warp("spawn", null);
        world.database.save(warp);
        world.step("its owner");
        warp.setOwner(owner);
        world.show(warp);
    }

    private static void insertFails(World world) {
        world.mysql.fail("INSERT INTO warps (name, host, visits, is_public) VALUES (?, ?, ?, ?)", "Duplicate entry 'spawn'");

        world.mayFail(() -> world.database.insert(new Warp("spawn", "build-1")));
        world.showCached(Warp.class);
    }

    private static void insertLocked(World world) {
        world.mysql.answer("SELECT * FROM receipts WHERE id = ?", List.of(1), row("id", 1, "label", "a", "created_at", MADE, "updated_at", null));

        Receipt receipt = new Receipt("a");
        world.database.insert(receipt);
        world.show(receipt);
    }

    private static void saveOneField(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        warp.setHost("build-2");
        world.step("again, with the same value");
        warp.setHost("build-2");
        world.show(warp);
    }

    private static void saveSeveralFields(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        warp.waitBeforeSave();
        warp.setName("market");
        warp.setHost(null);
        warp.setVisits(12);
        warp.setPublic(false);
        warp.setOpenedAt(LocalDateTime.of(2024, 5, 6, 7, 8, 9));
        warp.save(true);
        world.show(warp);
    }

    private static void saveNothing(World world) {
        Scenarios.readWarp(world, 4, "spawn").save();
        world.step("never read, never inserted");
        world.database.save(new Warp("market", "build-1")).save();
    }

    private static void saveFails(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        world.mysql.fail("UPDATE warps SET `name` = ?, `host` = ?, `visits` = ?, `is_public` = ?, `opened` = ?, "
                + "`created_at` = ?, `updated_at` = ?, `updated_at` = ? WHERE id = ?", "Data too long for column 'host'");
        world.mayFail(() -> warp.setHost("build-2"));
        world.step("the field is still to be saved");
        world.mayFail(warp::save);
    }

    private static void saveLater(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        warp.waitBeforeSave();
        warp.setHost("build-2");
        warp.save();
        world.step("forced");
        warp.save(true);
        world.step("no longer waiting");
        warp.setHost("build-3");
    }

    private static void saveCachedBeforeInsert(World world) {
        Warp warp = new Warp("spawn", "build-1");
        world.attach(warp);
        warp.cache();
        warp.setHost("build-2");
        world.show(warp);
    }

    private static void insertOrSave(World world) {
        world.mysql.answer(WARP_BY_ID, List.of(1), warp(1, "spawn"));
        Warp warp = new Warp("spawn", "build-1");
        world.database.save(warp);
        world.step("saved this time, with nothing to save");
        warp.insertOrSave();
    }

    private static void delete(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        warp.delete();
        world.showCached(Warp.class);
        world.step("fails");
        Warp other = Scenarios.readWarp(world, 5, "market");
        world.mysql.fail("DELETE FROM warps WHERE id = ?", "Cannot delete a parent row");
        world.mayFail(other::delete);
        world.showCached(Warp.class);
    }

    private static void deleteKeptInCache(World world) {
        Scenarios.readWarp(world, 4, "kept").delete();
        world.showCached(Warp.class);
    }

    private static void locked(World world) {
        world.mysql.answer("SELECT * FROM receipts", null, row("id", 2, "label", "a", "created_at", MADE, "updated_at", MADE));
        Receipt receipt = world.database.filter(Receipt.class).getOne();
        receipt.setLabel("b");
        receipt.delete();
        world.show(receipt);
    }

    private static void findById(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        world.show(warp);
        world.showCached(Warp.class);
        world.step("another");
        world.show(world.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", 5))).getOne());
    }

    private static void findFails(World world) {
        world.mysql.fail(WARP_BY_ID, "Table 'warps' doesn't exist");
        world.mayFail(() -> world.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", 4))).getOne());
    }

    private static void findWithoutAColumn(World world) {
        world.mysql.answer("SELECT * FROM warps", null, row("id", 4, "name", "spawn", "owner_id", null));
        world.show(world.database.filter(Warp.class).getOne());
    }

    private static void findNotValid(World world) {
        world.mysql.answer("SELECT * FROM warps", null, warp(4, "spawn"), warp(5, "lost"));
        world.show(world.database.filter(Warp.class).getAll().toList());
        world.showCached(Warp.class);
    }

    private static void findOrMake(World world) {
        world.show(world.database.filter(Warp.class).sql(sql -> sql.where("name", "spawn")).def(() -> {
            Warp made = new Warp("spawn", "build-1");
            world.database.insert(made);
            return made;
        }).getOne());
        world.step("or a failure of ours");
        world.mayFail(() -> world.database.filter(Warp.class).sql(sql -> sql.where("name", "market"))
                .getOneOrThrow(() -> new IllegalArgumentException("Warp not found")));
    }

    private static void findSeveral(World world) {
        world.mysql.answer("SELECT * FROM warps", null, warp(4, "spawn"), warp(5, "market"), warp(6, "port"));
        world.show(world.database.filter(Warp.class).getAll().toList());
        world.mysql.write("-> " + world.database.filter(Warp.class).getN(2).count());
    }

    private static void cacheFirst(World world) {
        Scenarios.readWarp(world, 4, "spawn");
        world.step("in the cache");
        world.show(world.database.filter(Warp.class).cache(warp -> warp.getName().equals("spawn"))
                .sql(sql -> sql.where("name", "spawn")).getOne());
        world.step("not in the cache");
        world.show(world.database.filter(Warp.class).cache(warp -> warp.getName().equals("market"))
                .sql(sql -> sql.where("name", "market")).getOne());
    }

    private static void cacheOnly(World world) {
        Scenarios.readWarp(world, 4, "spawn");
        world.step("only");
        world.show(world.database.filter(Warp.class).cache(warp -> warp.getId() == 4).disableSql().getOne());
        world.show(world.database.filter(Warp.class).cache(warp -> warp.getId() == 5).disableSql().getOne());
    }

    private static void cacheThenRows(World world) {
        world.mysql.answer("SELECT * FROM warps", null, warp(4, "spawn"), warp(5, "market"));
        world.show(world.database.filter(Warp.class).cache(warp -> warp.getId() == 5).getAll().toList());
        world.showCached(Warp.class);
    }

    private static void saveInCache(World world) {
        world.mysql.answer("SELECT * FROM warps", null, warp(4, "spawn"));
        world.show(world.database.filter(Warp.class).saveInCache().getAll().toList());
        world.show(world.database.filter(Warp.class).saveInCache().getOne());
        world.showCached(Warp.class);
    }

    private static void expire(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        Warp kept = Scenarios.readWarp(world, 5, "kept");
        world.step("now");
        warp.expireNow();
        kept.expireNow();
        world.showCached(Warp.class);
        world.step("all");
        world.emptyCache();
        world.showCached(Warp.class);
    }

    private static void where(World world) {
        UUID uuid = UUID.fromString("99999999-8888-7777-6666-555555555555");
        List<Where> conditions = List.of(
                new Where("name", "spawn"), new Where("visits", 3), new Where("is_public", true), new Where("uuid", uuid),
                new Where("sort", Order.Direction.ASC), new Where("opened", LocalDateTime.of(2024, 3, 1, 10, 0)),
                new Where("opened", MADE), new Where("host", null), new Where("visits", List.of(1, 2)),
                new Where.In("world", List.of("overworld", "nether")), new Where.In("id", List.of(1, 2, 3)), new Where.In("id", List.of()),
                new Where.NotIn("world", List.of("end")), new Where.NotIn("id", List.of()),
                new Where.IsNull("host"), new Where.NotNull("host"),
                new Where.Like("name", "sp%"), new Where.NotLike("name", "sp%"),
                new Where.Not("is_public", true), new Where.NotEqual("visits", 3));
        for (Where condition : conditions) world.database.filter(Warp.class).sql(sql -> sql.where(condition)).getAll();

        world.step("together");
        world.database.filter(Warp.class).sql(sql -> sql.where("host", "build-1").where(new Where.IsNull("owner_id"),
                new Where.In("world", List.of("overworld", "nether")), new Where.NotEqual("visits", 3))).getAll();
    }

    private static void orderGroupLimit(World world) {
        world.database.filter(Warp.class).sql(sql -> sql.orderBy("visits", Order.Direction.DESC).limit(5)).getAll();
        world.database.filter(Warp.class).sql(sql -> sql.where("host", "build-1").groupBy(new Selector("world"), new Selector("host"))
                .orderBy(new Order("world", Order.Direction.ASC), new Order("id", Order.Direction.DESC)).limit(1)).getAll();
    }

    private static void count(World world) {
        world.mysql.answer("SELECT COUNT(*) FROM warps", null, row("1", 12));
        world.mysql.write("-> " + world.count(Warp.class, null));
        world.mysql.write("-> " + world.count(Warp.class, sql -> sql.where("host", "build-1")));
        world.mysql.fail("SELECT COUNT(*) FROM warps", "Table 'warps' doesn't exist");
        world.mysql.write("-> " + world.count(Warp.class, null));
    }

    private static void belongsTo(World world) {
        world.mysql.answer(WARP_BY_ID, List.of(4), warp(4, "spawn", "owner_id", 7));
        world.mysql.answer("SELECT * FROM owners WHERE id = ?", List.of(7), row("id", 7, "name", "Ada", "created_at", MADE, "updated_at", null));
        world.mysql.answer("SELECT * FROM warps WHERE owner_id = ?", List.of(7), warp(4, "spawn", "owner_id", 7), warp(5, "market", "owner_id", 7));

        Warp warp = world.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", 4))).getOne();
        world.show(warp);
        world.show(warp.getOwner());
        world.step("its owner changes");
        warp.setOwner(null);
        world.step("one whose owner is gone");
        world.mysql.answer(WARP_BY_ID, List.of(6), warp(6, "port", "owner_id", 8));
        world.show(world.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", 6))).getOne());
    }

    private static void hasMany(World world) {
        Owner owner = Scenarios.owner(world);
        world.show(owner);
        world.show(owner.getWarps().stream().filter(warp -> warp.getId() == 5).findFirst().orElse(null));
        world.step("its warps are in the cache");
        owner.refresh();
        world.show(owner);
        world.step("one with none");
        world.mysql.answer("SELECT * FROM owners WHERE id = ?", List.of(8), row("id", 8, "name", "Alan", "created_at", MADE, "updated_at", null));
        world.show(world.database.filter(Owner.class).sql(sql -> sql.where(new Where("id", 8))).getOne());
    }

    private static void hasManyWithTable(World world) {
        world.mysql.answer("SELECT * FROM ranks", null, Scenarios.rank());
        world.mysql.answer("SELECT * FROM rank_permissions WHERE rank_id = ?", List.of(3), row("rank_id", 3, "permission_id", 1), row("rank_id", 3, "permission_id", 2));
        world.mysql.answer("SELECT * FROM permissions WHERE id IN (?, ?)", List.of("1", "2"),
                row("id", 1, "slug", "ban", "created_at", MADE, "updated_at", null), row("id", 2, "slug", "kick", "created_at", MADE, "updated_at", null));

        PlatformRank rank = world.database.filter(PlatformRank.class).getOne();
        world.show(rank);
        world.showCached(Permission.class);
    }

    private static void hasManyWithTableEmpty(World world) {
        world.mysql.answer("SELECT * FROM ranks", null, Scenarios.rank());
        world.show(world.database.filter(PlatformRank.class).getOne());
    }

    private static void hasManyWithTableFails(World world) {
        world.mysql.answer("SELECT * FROM ranks", null, Scenarios.rank());
        world.mysql.fail("SELECT * FROM rank_permissions WHERE rank_id = ?", "Table 'rank_permissions' doesn't exist");
        world.show(world.database.filter(PlatformRank.class).getOne());
    }

    private static void hasManyWithTableOfOwned(World world) {
        Scenarios.team(world);
        world.mysql.answer("SELECT * FROM team_warps WHERE team_id = ?", List.of(9), row("team_id", 9, "warp_id", 4), row("team_id", 9, "warp_id", 5));
        world.mysql.answer("SELECT * FROM warps WHERE id IN (?, ?)", List.of("4", "5"), warp(4, "spawn"), warp(5, "market"));
        world.show(world.database.filter(Team.class).getOne());
    }

    private static void hasOne(World world) {
        world.mysql.answer("SELECT * FROM features", null, row("id", 2, "name", "BLOCK_PHYSICS", "created_at", MADE, "updated_at", null));
        world.mysql.answer("SELECT * FROM feature_values WHERE feature_id = ?", List.of(2),
                row("id", 6, "feature_value", "true", "feature_id", 2, "created_at", MADE, "updated_at", null));
        Feature feature = world.database.filter(Feature.class).getOne();
        world.show(feature);
        world.show(feature.getValue());
    }

    private static void hasOneWithTable(World world) {
        Scenarios.team(world);
        world.mysql.answer("SELECT * FROM team_badges WHERE team_id = ?", List.of(9), row("team_id", 9, "badge_id", 3));
        world.mysql.answer("SELECT * FROM badges WHERE id = ?", List.of(3), row("id", 3, "colour", "red", "created_at", MADE, "updated_at", null));
        world.show(world.database.filter(Team.class).getOne());
        world.step("fails");
        world.mysql.fail("SELECT * FROM team_badges WHERE team_id = ?", "Table 'team_badges' doesn't exist");
        world.show(world.database.filter(Team.class).getOne());
    }

    private static void matchedClass(World world) {
        world.database.matches().registerMatch(AbstractRank.class, PlatformRank.class);
        world.mysql.answer("SELECT * FROM members", null, row("id", 1, "uuid", "99999999", "rank_id", 3, "created_at", MADE, "updated_at", null));
        world.mysql.answer("SELECT * FROM ranks WHERE id = ?", List.of(3), Scenarios.rank());
        world.show(world.database.filter(Member.class).getOne());
        world.step("asked for");
        world.show(world.database.filter(world.database.matches().match(AbstractRank.class)).cache(rank -> rank.getId() == 3).getOne());
    }

    private static void refresh(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        world.mysql.answer(WARP_BY_ID, List.of(4), warp(4, "spawn", "host", "build-9", "visits", null));
        warp.refresh();
        world.show(warp);
        world.step("a row that is gone");
        world.mysql.answer(WARP_BY_ID, List.of(4));
        warp.refresh();
        world.show(warp);
        world.step("fails");
        world.mysql.fail(WARP_BY_ID, "Table 'warps' doesn't exist");
        world.mayFail(warp::refresh);
    }

    /** MySQL gives a {@code TIMESTAMP} as a Timestamp and a {@code DATETIME} as a LocalDateTime. */
    private static void dates(World world) {
        Warp warp = Scenarios.readWarp(world, 4, "spawn");
        warp.setOpenedAt(LocalDateTime.of(2025, 1, 2, 3, 4, 5));
        world.step("a DATETIME");
        world.mysql.answer(WARP_BY_ID, List.of(5), warp(5, "market", "opened", LocalDateTime.of(2024, 3, 1, 10, 0)));
        world.show(world.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", 5))).getOne());
        world.step("a new one with a date");
        Warp made = new Warp("port", "build-1");
        made.waitBeforeSave();
        made.setOpenedAt(LocalDateTime.of(2025, 1, 2, 3, 4, 5));
        world.database.insert(made);
    }

    private static void nullValues(World world) {
        world.mysql.answer(WARP_BY_ID, List.of(4), row("id", 4, "name", null, "host", null, "visits", null, "is_public", null,
                "opened", null, "owner_id", null, "created_at", null, "updated_at", null));
        Warp warp = world.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", 4))).getOne();
        world.show(warp);
        warp.setName("spawn");
        world.step("already known");
        warp.setName(null);
        world.step("a new one");
        world.database.insert(new Warp(null, null));
    }

    private static void blob(World world) {
        world.database.addParser(world.blobParser(), 5);
        world.mysql.answer("SELECT * FROM chests WHERE id = ?", List.of(1), row("id", 1, "name", "a", "content", "3 stones".getBytes(), "created_at", MADE, "updated_at", null));
        Chest chest = new Chest("a", "3 stones");
        world.database.insert(chest);
        world.show(chest);
        world.step("changed");
        chest.setContent("4 stones");
    }

    private static void ownSelect(World world) throws SQLException {
        world.mysql.answer("SELECT username, COUNT(*) AS total FROM clients WHERE username IS NOT NULL", null, row("username", "Ada", "total", 2));
        try (SelectQueryBuilder<Object> query = new SelectQueryBuilder<>(world.query())) {
            query.select("username").select(new Selector("COUNT(*)").as("total")).from("clients").where(new Where.NotNull("username"));
            ResultSet rows = query.execute();
            while (rows.next()) world.mysql.write("-> " + rows.getString("username") + " " + rows.getInt("total"));
        }
    }

    private static void ownInsert(World world) throws SQLException {
        try (InsertQueryBuilder<Object> query = new InsertQueryBuilder<>(world.query())) {
            query.insert("migrated_at", new java.util.Date(MADE.getTime())).insert(new Insert("file_name", "a.sql"), new Insert("folder_name", null)).into("migrations");
            query.execute();
        }
    }

    private static void writtenQuery(World world) throws SQLException {
        world.prepare("create unique index migrations_file_name_uindex on migrations (file_name)");
        world.prepare("UPDATE warps SET host = 'build-2'");
        world.prepare("a text without a table");
    }

    private static Warp readWarp(World world, int id, String name) {
        world.mysql.answer(WARP_BY_ID, List.of(id), warp(id, name));
        return world.database.filter(Warp.class).sql(sql -> sql.where(new Where("id", id))).getOne();
    }

    private static Owner owner(World world) {
        world.mysql.answer("SELECT * FROM owners WHERE id = ?", List.of(7), row("id", 7, "name", "Ada", "created_at", MADE, "updated_at", null));
        world.mysql.answer("SELECT * FROM warps WHERE owner_id = ?", List.of(7), warp(4, "spawn", "owner_id", 7), warp(5, "market", "owner_id", 7));
        return world.database.filter(Owner.class).sql(sql -> sql.where(new Where("id", 7))).getOne();
    }

    private static void team(World world) {
        world.mysql.answer("SELECT * FROM teams", null, row("id", 9, "name", "Reds", "created_at", MADE, "updated_at", null));
    }

    private static Map<String, Object> rank() {
        return row("id", 3, "slug", "staff", "created_at", MADE, "updated_at", null);
    }
}
