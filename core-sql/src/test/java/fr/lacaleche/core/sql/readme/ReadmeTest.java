package fr.lacaleche.core.sql.readme;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.Subscription;
import fr.lacaleche.core.settings.CalecheSettings;
import fr.lacaleche.core.sql.Database;
import fr.lacaleche.core.sql.model.ModelChange;
import fr.lacaleche.core.sql.morph.builder.Order;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.Where;
import fr.lacaleche.core.sql.morph.query.SimpleQuery;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The examples of README.md are the code of this package: they compile, and each line is found here. */
class ReadmeTest {

    @Test
    void theExamplesAreCodeThatCompiles() throws IOException {
        String code = "";
        for (String file : List.of("ReadmeTest", "Warp", "Owner"))
            code += ReadmeTest.withoutSpaces(Files.readString(Path.of("src/test/java/fr/lacaleche/core/sql/readme", file + ".java")));

        List<String> examples = Pattern.compile("```java\n(.*?)```", Pattern.DOTALL).matcher(Files.readString(Path.of("README.md")))
                .results().map(result -> result.group(1)).toList();

        assertEquals(7, examples.size());
        for (String example : examples)
            for (String part : example.split("\n\n")) assertTrue(code.contains(ReadmeTest.withoutSpaces(part)), "Not in the code:\n" + part);
    }

    static Database open(CalecheSettings settings, Server server) {
        DebugMode debug = new DebugMode(settings.dev());
        Database database = new Database(settings.sql(), server::isMainThread, debug);
        if (!database.open()) throw new IllegalStateException("No database, no server");
        return database;
    }

    static void write(Database database, Owner owner) {
        Warp warp = database.insert(new Warp("spawn", owner));
        warp.setName("lobby");
        warp.delete();
    }

    static Warp byId(Database database, int id) {
        Warp warp = database.filter(Warp.class)
                .cache(cached -> cached.getId() == id)
                .sql(sql -> sql.where(new Where("id", id)))
                .getOne();
        return warp;
    }

    static List<String> namesOf(Database database, Owner owner) throws SQLException {
        List<String> names = new ArrayList<>();
        try (SelectQueryBuilder<Object> query = new SelectQueryBuilder<>(new SimpleQuery<>(database.datastore()))) {
            ResultSet rows = query.select("name").from("warps").where(new Where("owner_id", owner.getId())).execute();
            while (rows.next()) names.add(rows.getString("name"));
        }
        return names;
    }

    static List<Warp> read(Database database) {
        Warp spawn = database.filter(Warp.class)
                .cache(warp -> warp.getName().equals("spawn"))
                .sql(sql -> sql.where("name", "spawn"))
                .getOne();

        List<Warp> latest = database.filter(Warp.class)
                .sql(sql -> sql.orderBy("opened_at", Order.Direction.DESC).limit(5))
                .getAll()
                .toList();
        return spawn == null ? latest : List.of(spawn);
    }

    static Subscription follow(Database database, WarpMap map) {
        Subscription subscription = database.onChange(change -> {
            if (change.model() instanceof Warp warp) map.update(change.kind(), warp);
        });
        return subscription;
    }

    private static String withoutSpaces(String text) {
        return text.replaceAll("\\s+", "");
    }

    interface Server {

        boolean isMainThread();
    }

    interface WarpMap {

        void update(ModelChange.Kind kind, Warp warp);
    }
}
