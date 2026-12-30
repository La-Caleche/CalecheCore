package fr.lacaleche.core.sql;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.settings.Secret;
import fr.lacaleche.core.settings.SqlSettings;
import fr.lacaleche.core.sql.fixture.FakeMySql;

/** A database whose connection is a {@link FakeMySql}. */
final class FakeDatabase {

    static final SqlSettings SETTINGS = new SqlSettings("localhost", 3306, "core", "pipe", new Secret("not-to-be-seen"));

    private FakeDatabase() {
    }

    static Database open(FakeMySql mysql) {
        return FakeDatabase.open(mysql, new DebugMode(false));
    }

    static Database open(FakeMySql mysql, DebugMode debug) {
        Database database = new Database(SETTINGS, () -> false, debug, new SqlConnection("a fake one", debug, mysql::connect));
        if (!database.open()) throw new IllegalStateException("The fake database did not open");
        return database;
    }
}
