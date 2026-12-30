package fr.lacaleche.core.sql;

import fr.lacaleche.core.sql.fixture.FakeMySql;
import fr.lacaleche.core.sql.fixture.Scenarios;
import fr.lacaleche.core.sql.fixture.TracedModel;
import fr.lacaleche.core.sql.fixture.World;
import fr.lacaleche.core.sql.model.ModelChange;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * The files of {@code core-2.0.9} are what the published Core 2.0.9 did with the same scenarios and the same fake MySQL:
 * the queries with their values, the calls made on the models, the changes told, what was read. A line that differs is a
 * plugin that breaks.
 */
class SameAsCore2Test {

    static Set<String> scenarios() {
        return Scenarios.all().keySet();
    }

    @ParameterizedTest
    @MethodSource("scenarios")
    void doesWhatCore2Did(String scenario) throws Exception {
        FakeMySql mysql = new FakeMySql();
        try (Database database = FakeDatabase.open(mysql)) {
            database.onChange(change -> mysql.write("told " + SameAsCore2Test.shown(change)));
            TracedModel.traceTo(mysql::write);

            Scenarios.all().get(scenario).run(new World(mysql, database));

            assertEquals(this.recorded(scenario), String.join("\n", mysql.lines()) + "\n");
            assertEquals(0, mysql.openStatements(), "statements left open");
        }
    }

    private static String shown(ModelChange change) {
        return change.kind().name().toLowerCase(Locale.ROOT) + " " + change.model().getClass().getSimpleName() + " #" + change.model().getId();
    }

    /** Without its last line, the statements left open: Core 2 forgot one when a joining table could not be read. */
    private String recorded(String scenario) throws IOException {
        try (InputStream file = SameAsCore2Test.class.getResourceAsStream("/core-2.0.9/" + scenario + ".txt")) {
            assertNotNull(file, "Core 2.0.9 was not recorded for " + scenario);
            return new String(file.readAllBytes(), StandardCharsets.UTF_8).replaceFirst("open statements: \\d+\n$", "");
        }
    }
}
