package fr.lacaleche.core.sql;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.event.Subscription;
import fr.lacaleche.core.settings.SqlSettings;
import fr.lacaleche.core.sql.cache.ModelCache;
import fr.lacaleche.core.sql.filter.ModelFilter;
import fr.lacaleche.core.sql.model.ClassMatcher;
import fr.lacaleche.core.sql.model.ModelChange;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.parser.BelongsToParser;
import fr.lacaleche.core.sql.morph.parser.HasManyParser;
import fr.lacaleche.core.sql.morph.parser.HasOneParser;
import fr.lacaleche.core.sql.morph.parser.Parser;
import fr.lacaleche.core.sql.morph.parser.PropertiesParser;
import fr.lacaleche.core.sql.morph.parser.SetIdParser;
import fr.lacaleche.core.sql.morph.parser.SqlParser;
import fr.lacaleche.core.sql.morph.query.Datastore;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/**
 * A MySQL database and the models read from it. The server's entry class makes one, opens it, and closes it when the
 * server stops.
 *
 * <p>Every query holds the thread that asks for it until MySQL answers. If MySQL goes silent, {@link #close} waits for
 * 10 seconds at most, then cuts the query.
 */
public final class Database implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(Database.class);

    private final SqlSettings settings;
    private final BooleanSupplier onMainThread;
    private final DebugMode debug;
    private final SqlConnection connection;
    private final QueryLog queries;
    private final Datastore datastore = new Datastore(this);
    private final SqlParser parser = new SqlParser();
    private final ModelCache cache = new ModelCache();
    private final ClassMatcher matches = new ClassMatcher();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    /**
     * @param onMainThread whether the thread that asks is the one that runs the game: an insert, a save or a delete there
     *                     is a warning in the logs, a read is not
     * @param debug        shows the queries on a developer's computer, whose MySQL also gives its public key to who asks
     */
    public Database(SqlSettings settings, BooleanSupplier onMainThread, DebugMode debug) {
        this(settings, onMainThread, debug, SqlConnection.mySql(settings, debug));
    }

    Database(SqlSettings settings, BooleanSupplier onMainThread, DebugMode debug, SqlConnection connection) {
        this.settings = settings;
        this.onMainThread = onMainThread;
        this.debug = debug;
        this.connection = connection;
        this.queries = new QueryLog(debug);

        this.addParser(new SetIdParser(), 0);
        this.addParser(new PropertiesParser(), 1);
        this.addParser(new HasOneParser(), 2);
        this.addParser(new HasManyParser(), 3);
        this.addParser(new BelongsToParser(), 4);
    }

    /** @return false when MySQL cannot be reached, which is told in the logs, and when the database is open already */
    public boolean open() {
        return this.connection.open();
    }

    /**
     * Ends the connection for good, and empties the cache. The MySQL driver keeps a thread of its own,
     * {@code mysql-cj-abandoned-connection-cleanup}: a daemon, which does not keep the server from stopping.
     */
    @Override
    public void close() {
        this.connection.close();
        this.cache.clear();
        this.listeners.clear();
    }

    /**
     * Starts a search among the models of a class. It reads the table: the cache is looked at only when
     * {@link ModelFilter#cache} is given a condition.
     */
    public <T extends SqlModel> ModelFilter<T> filter(Class<? extends T> model) {
        return new ModelFilter<>(this, model);
    }

    /** Writes a new model, and reads it back with its id. From then on the model saves and deletes itself. */
    public <T extends SqlModel> T insert(T model) {
        model.attachTo(this);
        model.insert();
        return model;
    }

    /**
     * Inserts a model that has no id yet. For one that has, writes every column of its row, if at least one field changed
     * since it was read.
     */
    public <T extends SqlModel> T save(T model) {
        model.attachTo(this);
        model.insertOrSave();
        return model;
    }

    /**
     * Follows what this server changes in the database. The listener runs on the thread that made the change, once it is
     * written.
     *
     * <p>It is told of what it writes itself: one that writes at each change never ends. It is also told of the rows of
     * the table {@code logs}, a {@link fr.lacaleche.core.sql.model.Log} for each change.
     */
    public Subscription onChange(Consumer<ModelChange> told) {
        Listener listener = new Listener(told);
        this.listeners.add(listener);
        return listener;
    }

    /** Called by a model once its change is written. */
    public void tell(ModelChange change) {
        this.listeners.forEach(listener -> listener.tell(change));
    }

    /**
     * Teaches Morph an annotation of a platform's own. For the entry class of a server, before it opens the database:
     * nothing takes a parser back.
     *
     * @param priority after the parsers of a lower one; those of this module go from 0 to 4
     */
    public void addParser(Parser parser, int priority) {
        this.parser.add(parser, priority);
    }

    public String name() {
        return this.settings.database();
    }

    public boolean isMainThread() {
        return this.onMainThread.getAsBoolean();
    }

    /** What this server shows to who develops it. */
    public DebugMode debug() {
        return this.debug;
    }

    /** Where a query written by hand goes, for a developer to see it as the others. */
    public QueryLog queries() {
        return this.queries;
    }

    /** @return the connection of the moment: do not keep it, another replaces it every five minutes */
    public Connection connection() {
        return this.connection.get();
    }

    public Datastore datastore() {
        return this.datastore;
    }

    public SqlParser parser() {
        return this.parser;
    }

    public ModelCache cache() {
        return this.cache;
    }

    public ClassMatcher matches() {
        return this.matches;
    }

    private final class Listener implements Subscription {

        private final Consumer<ModelChange> told;
        private volatile boolean closed;

        private Listener(Consumer<ModelChange> told) {
            this.told = told;
        }

        private void tell(ModelChange change) {
            if (this.closed) return;
            try {
                this.told.accept(change);
            } catch (Throwable throwable) { // The change is written: who made it would believe that it failed.
                LOGGER.error("{} failed on {}, the next ones run", this.told.getClass().getName(), change, throwable);
            }
        }

        @Override
        public void close() {
            this.closed = true;
            Database.this.listeners.remove(this);
        }
    }
}
