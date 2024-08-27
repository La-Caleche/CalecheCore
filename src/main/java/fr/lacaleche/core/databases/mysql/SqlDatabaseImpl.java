package fr.lacaleche.core.databases.mysql;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.morph.DatastoreImpl;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.parser.parsers.*;
import fr.lacaleche.core.databases.mysql.morph.parser.strategy.SqlStrategyFactory;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SqlDatabaseImpl implements SqlDatabase {

    private static final int REFRESH_TIME = 5 * 60 * 1000;

    private Connection connection;
    private ScheduledExecutorService scheduler;
    private final Datastore datastore;
    private final SqlStrategyFactory sqlStrategyFactory;

    private List<IPair<Integer, Class<? extends AbstractParser>>> parsers;

    public SqlDatabaseImpl() {
        this.datastore = new DatastoreImpl(this);
        this.sqlStrategyFactory = new SqlStrategyFactory();

        this.parsers = new ArrayList<>();

        this.addParser(SetIdParser.class, 0);
        this.addParser(PropertiesParser.class, 1);
        this.addParser(HasOneParser.class, 2);
        this.addParser(HasManyParser.class, 3);
        this.addParser(BelongsToParser.class, 4);
    }

    @Override
    public String getName() {
        Core core = Core.get();
        Config config = core.getConfig();
        return config.getString("sql.database");
    }

    @Override
    public boolean openConnection() {
        if (Core.get().isDisabling()) {
            Logger.warn("Core is disabling, can't open SQL connection.");
            if (this.scheduler != null) this.scheduler.shutdownNow();
            return false;
        }

        try {
            if (this.connection != null && !this.connection.isClosed()) return false;
        } catch (SQLException e) {
            Logger.err("SQL ERROR: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }

        if (!this.connect()) return false;

        if (this.scheduler == null) {
            this.scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(this::refreshConnection, REFRESH_TIME, REFRESH_TIME, TimeUnit.MILLISECONDS);
        }

        Logger.customDebugWCheck("SQL Connection opened!");
        return true;
    }

    @Override
    public Connection getConnection() {
        return connection;
    }

    @Override
    public boolean closeConnection(boolean systemExit) {
        try {
            Class.forName("com.mysql.cj.protocol.ExportControlled");
            if (systemExit) {
                scheduler.shutdown();
                try {
                    Logger.customDebug("Waiting for SQL scheduler to close, 5 seconds timeout...");
                    if (!scheduler.awaitTermination(5, TimeUnit.SECONDS))
                        scheduler.shutdownNow();
                } catch (InterruptedException e) {
                    scheduler.shutdownNow();
                }
            }

            if (connection != null && !connection.isClosed())
                connection.close();
        } catch (Exception e) {
            Logger.err("Erreur à la fermeture des connexions SQL:" + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }
        Logger.customDebugWCheck("SQL Connection closed!");
        return true;
    }

    @Override
    public Datastore getDatastore() {
        return this.datastore;
    }

    @Override
    public List<IPair<Integer, Class<? extends AbstractParser>>> getParsers() {
        return parsers;
    }

    @Override
    public void addParser(Class<? extends AbstractParser> parser, int priority) {
        this.parsers.add(new Pair<>(priority, parser));
    }

    @Override
    public SqlStrategyFactory getSqlStrategyFactory() {
        return sqlStrategyFactory;
    }

    private void refreshConnection() {
        try {
            if (!this.connection.isClosed()) {
                this.closeConnection(false);
                this.openConnection();
            } else this.openConnection();
        } catch (SQLException e) {
            Logger.err("SQL ERROR:" + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
        }
    }

    private boolean connect() {
        Core core = Core.get();
        Config config = core.getConfig();

        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Manually load the driver to avoid class not found exception.. (I don't know why it's not working without this line)
            this.connection = DriverManager.getConnection("jdbc:mysql://%s:%s/%s?useSSL=false".formatted(config.getString("sql.host"), config.getString("sql.port"), config.getString("sql.database")), config.getString("sql.username"), config.getString("sql.password"));

            if (!this.connection.isValid(1000)) {
                Logger.warn("SQLError : DB Connection invalid!");
                return false;
            }

            return true;
        } catch (SQLException e) {
            Logger.err("SQL ERROR: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        } catch (ClassNotFoundException e) {
            Logger.err("Missing MySQL Driver: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }
    }

}
