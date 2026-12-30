package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.Database;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.SelectQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.SimpleQueryBuilder;
import fr.lacaleche.core.sql.morph.query.SimpleQuery;

import java.sql.SQLException;
import java.util.Collection;
import java.util.function.Consumer;

/** What a scenario acts on: a database that is not there, and what is written of its life. */
public final class World {

    final FakeMySql mysql;
    final Database database;

    public World(FakeMySql mysql, Database database) {
        this.mysql = mysql;
        this.database = database;
    }

    void step(String name) {
        this.mysql.write("");
        this.mysql.write("# " + name);
    }

    void show(SqlModel model) {
        this.mysql.write("-> " + Shown.of(model));
    }

    void show(Collection<? extends SqlModel> models) {
        this.mysql.write("-> " + Shown.of(models));
    }

    <T extends SqlModel> void showCached(Class<T> model) {
        this.mysql.write("in the cache: " + Shown.of(this.database.cache().get(model)));
    }

    void emptyCache() {
        this.database.cache().clear();
    }

    void mayFail(Runnable action) {
        try {
            action.run();
            this.mysql.write("-> done");
        } catch (RuntimeException exception) {
            StringBuilder text = new StringBuilder("-> fails, ").append(exception.getClass().getSimpleName());
            Throwable cause = exception;
            while (cause.getCause() != null) {
                cause = cause.getCause();
                text.append(" of ").append(cause.getClass().getSimpleName());
            }
            this.mysql.write(text.append(": ").append(cause.getMessage()).toString());
        }
    }

    void attach(SqlModel model) {
        model.attachTo(this.database);
    }

    <T extends SqlModel> int count(Class<T> model, Consumer<SelectQueryBuilder<T>> sql) {
        return this.database.datastore().count(model, sql);
    }

    SimpleQuery<Object> query() {
        return new SimpleQuery<>(this.database.datastore());
    }

    void prepare(String text) throws SQLException {
        try (SimpleQueryBuilder<Object> query = new SimpleQueryBuilder<>(this.query(), text)) {
            query.prepare();
        }
    }

    TextBlobParser blobParser() {
        return new TextBlobParser();
    }
}
