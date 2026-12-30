package fr.lacaleche.core.sql;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.settings.SqlSettings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Duration;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** One connection to MySQL, replaced by a new one every five minutes until it is closed. */
final class SqlConnection implements AutoCloseable {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqlConnection.class);
    private static final Duration REPLACED_EVERY = Duration.ofMinutes(5);
    /** To open, and for each of the two waits of the close. A query has no limit: a migration can be long. */
    private static final Duration PATIENCE = Duration.ofSeconds(5);

    private final String address;
    private final DebugMode debug;
    private final Opener opener;
    private final Duration patience;
    private volatile Connection connection;
    private volatile boolean closed;
    private ScheduledExecutorService scheduler;
    /** The connections that wait for their query in progress, each with the thread that closes it. */
    private final Map<Thread, Connection> closing = new ConcurrentHashMap<>();

    /** @param address names the database in the logs */
    SqlConnection(String address, DebugMode debug, Opener opener) {
        this(address, debug, opener, PATIENCE);
    }

    SqlConnection(String address, DebugMode debug, Opener opener, Duration patience) {
        this.address = address;
        this.debug = debug;
        this.opener = opener;
        this.patience = patience;
    }

    /** A developer's MySQL gives its public key to who asks. */
    static SqlConnection mySql(SqlSettings settings, DebugMode debug) {
        String url = SqlConnection.url(settings, debug.isDev());
        return new SqlConnection(SqlConnection.address(settings), debug, () -> {
            loadDriver();
            return SqlConnection.openInTime(properties -> DriverManager.getConnection(url, properties), settings);
        });
    }

    static Connection openInTime(Driver driver, SqlSettings settings) throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("user", settings.username());
        properties.setProperty("password", settings.password().value());
        // Without them, the driver waits for ever for a MySQL that accepts the connection and says nothing.
        properties.setProperty("connectTimeout", String.valueOf(PATIENCE.toMillis()));
        properties.setProperty("socketTimeout", String.valueOf(PATIENCE.toMillis()));

        Connection opened = driver.connect(properties);
        // Only to open: a query takes the time it needs.
        opened.setNetworkTimeout(Runnable::run, 0);
        return opened;
    }

    static String url(SqlSettings settings, boolean development) {
        return "jdbc:mysql://" + SqlConnection.address(settings) + "?useSSL=false" + (development ? "&allowPublicKeyRetrieval=true" : "");
    }

    private static String address(SqlSettings settings) {
        return "%s:%d/%s".formatted(settings.host(), settings.port(), settings.database());
    }

    boolean open() {
        if (this.closed) {
            LOGGER.warn("The database {} was closed, it cannot be opened again", this.address);
            return false;
        }

        try {
            if (this.connection != null && !this.connection.isClosed()) return false;
        } catch (SQLException exception) {
            LOGGER.error("Cannot tell whether the database {} is open", this.address, exception);
            return false;
        }
        return this.connect();
    }

    /** @throws IllegalStateException if it was never opened */
    Connection get() {
        if (this.connection == null)
            throw new IllegalStateException("The database %s is not open: call open() first, and see that it answers true".formatted(this.address));
        return this.connection;
    }

    /** The old one serves until the new one is there, and stays when MySQL gives none. */
    void replace() {
        if (!this.closed) this.connect();
    }

    /** Waits for the query in progress, but not for ever: a MySQL that went silent would hold the stop of the server. */
    @Override
    public void close() {
        synchronized (this) {
            this.closed = true;
        }
        if (this.scheduler != null) this.endReplacements();
        if (this.connection != null) this.disconnect(this.connection);
        this.closing.values().forEach(this::cut);
        LOGGER.atLevel(this.debug.detailLevel()).log("Disconnected from the database {}", this.address);
    }

    private boolean connect() {
        try {
            Connection opened = this.opener.open();
            if (opened.isValid((int) this.patience.toSeconds())) return this.use(opened);

            this.disconnect(opened);
            LOGGER.error("The database {} accepted the connection, then did not answer", this.address);
        } catch (SQLException | RuntimeException exception) { // One that comes out ends the replacements for ever.
            LOGGER.error("Cannot open the database {}, check the section sql of caleche.yml and that MySQL runs", this.address, exception);
        }
        return false;
    }

    /** One that opens after {@link #close} is closed at once, and nothing replaces it. */
    private boolean use(Connection opened) {
        boolean used;
        Connection ended;
        synchronized (this) {
            used = !this.closed;
            ended = used ? this.connection : opened;
            if (used) this.connection = opened;
            if (used && this.scheduler == null) this.replaceRegularly();
        }

        // Out of the lock, that close() takes.
        if (ended != null) this.disconnect(ended);
        if (used) LOGGER.atLevel(this.debug.detailLevel()).log("Connected to the database {}", this.address);
        return used;
    }

    private void replaceRegularly() {
        // A daemon: held by a MySQL that went silent, it would keep the server from ending.
        this.scheduler = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().name("sql-connection").daemon().factory());
        this.scheduler.scheduleAtFixedRate(this::replace, REPLACED_EVERY.toMillis(), REPLACED_EVERY.toMillis(), TimeUnit.MILLISECONDS);
    }

    private void endReplacements() {
        this.scheduler.shutdown();
        try {
            if (!this.scheduler.awaitTermination(this.patience.toMillis(), TimeUnit.MILLISECONDS)) this.scheduler.shutdownNow();
        } catch (InterruptedException exception) {
            this.scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * The driver waits for the query in progress, which may never end. It is given some time, then left to close alone:
     * the next replacements go on, and {@link #close} cuts it.
     */
    private void disconnect(Connection ended) {
        Thread thread = Thread.ofPlatform().name("sql-close").daemon().unstarted(() -> {
            this.waitAndDisconnect(ended);
            this.closing.remove(Thread.currentThread());
        });
        this.closing.put(thread, ended);
        thread.start();
        try {
            thread.join(this.patience);
        } catch (InterruptedException exception) { // Who stops the server waits no more.
            Thread.currentThread().interrupt();
        }
    }

    private void cut(Connection waiting) {
        LOGGER.warn("A connection to the database {} has not closed in time: it is cut, with its query if it has one", this.address);
        try {
            waiting.abort(Runnable::run);
        } catch (SQLException | RuntimeException exception) {
            LOGGER.error("The connection to the database {} could not be cut", this.address, exception);
        }
    }

    private void waitAndDisconnect(Connection ended) {
        try {
            if (!ended.isClosed()) ended.close();
        } catch (SQLException | RuntimeException exception) {
            LOGGER.error("The connection to the database {} did not close well", this.address, exception);
        }
    }

    /** DriverManager does not find by itself a driver that comes with a plugin or a mod. */
    private static void loadDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException exception) {
            throw new SQLException("The MySQL driver is not in this server: mysql:mysql-connector-java", exception);
        }
    }

    @FunctionalInterface
    interface Driver {

        Connection connect(Properties properties) throws SQLException;
    }

    @FunctionalInterface
    interface Opener {

        Connection open() throws SQLException;
    }
}
