package fr.lacaleche.core.databases.mysql;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.morph.DatastoreImpl;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.Parser;
import fr.lacaleche.core.databases.mysql.morph.parser.parsers.*;
import fr.lacaleche.core.databases.mysql.morph.parser.strategy.SqlStrategyFactory;
import fr.lacaleche.core.utils.CoreConfig;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.spongepowered.configurate.ConfigurationNode;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SqlDatabaseImpl implements SqlDatabase {

    private static final int REFRESH_TIME = 5 * 60 * 1000;

    private Connection connection;
    private ScheduledExecutorService scheduler;
    private final Datastore datastore;
    private final SqlStrategyFactory sqlStrategyFactory;

    private final List<IPair<Integer, Parser>> parsers;
    private final SqlParser defaultSqlParser;

    public SqlDatabaseImpl() {
        this.datastore = new DatastoreImpl(this);
        this.sqlStrategyFactory = new SqlStrategyFactory();

        this.parsers = new ArrayList<>();

        this.addParser(new SetIdParser(), 0);
        this.addParser(new PropertiesParser(), 1);
        this.addParser(new HasOneParser(), 2);
        this.addParser(new HasManyParser(), 3);
        this.addParser(new BelongsToParser(), 4);

        this.defaultSqlParser = new SqlParser(this.parsers);
    }

    @Override
    public String getName() {
        return Core.get().conf().getConfig().root().node("sql").node("database").getString();
    }

    @Override
    public boolean openConnection() {
        if (Core.get().isDisabling()) {
            Logger.warning("Core is disabling, can't open SQL connection.");
            if (this.scheduler != null) this.scheduler.shutdownNow();
            return false;
        }

        try {
            if (this.connection != null && !this.connection.isClosed()) return false;
        } catch (SQLException e) {
            Logger.error("SQL ERROR: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }

        if (!this.connect()) return false;

        if (this.scheduler == null) {
            this.scheduler = Executors.newScheduledThreadPool(1);
            scheduler.scheduleAtFixedRate(this::refreshConnection, REFRESH_TIME, REFRESH_TIME, TimeUnit.MILLISECONDS);
        }

        Logger.debugDev("SQL Connection opened!");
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
                    Logger.debug("Waiting for SQL scheduler to close, 5 seconds timeout...");
                    if (!scheduler.awaitTermination(5, TimeUnit.SECONDS))
                        scheduler.shutdownNow();
                } catch (InterruptedException e) {
                    scheduler.shutdownNow();
                }
            }

            if (connection != null && !connection.isClosed())
                connection.close();
        } catch (Exception e) {
            Logger.error("Erreur à la fermeture des connexions SQL:" + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }
        Logger.debugDev("SQL Connection closed!");
        return true;
    }

    @Override
    public Datastore getDatastore() {
        return this.datastore;
    }

    @Override
    public List<IPair<Integer, Parser>> getParsers() {
        return parsers;
    }

    @Override
    public void addParser(Parser parser, int priority) {
        this.parsers.add(new Pair<>(priority, parser));
        if (this.defaultSqlParser == null) return ;
        this.defaultSqlParser.reloadParserOrder(this.parsers);
    }

    @Override
    public SqlStrategyFactory getSqlStrategyFactory() {
        return sqlStrategyFactory;
    }

    @Override
    public SqlParser getDefaultSqlParser() {
        return defaultSqlParser;
    }

    private void refreshConnection() {
        try {
            if (this.connection.isClosed()) this.openConnection();
            else {
                this.closeConnection(false);
                this.openConnection();
            }
        } catch (SQLException e) {
            Logger.error("SQL ERROR:" + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
        }
    }

    private boolean connect() {
        final Core core = Core.get();
        final CoreConfig coreConfig = core.conf().getConfig();

        final ConfigurationNode sqlNode = coreConfig.root().node("sql");
        final StringBuilder urlBuilder = new StringBuilder("jdbc:mysql://")
                .append(sqlNode.node("host").getString())
                .append(":").append(sqlNode.node("port").getString())
                .append("/").append(sqlNode.node("database").getString())
                .append("?useSSL=false")
                .append(Core.get().conf().inDev() ? "&allowPublicKeyRetrieval=true" : "");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Manually load the driver to avoid class not found exception.. (I don't know why it's not working without this line)
            this.connection = DriverManager.getConnection(urlBuilder.toString(), sqlNode.node("username").getString(), sqlNode.node("password").getString());

            if (!this.connection.isValid(1000)) {
                Logger.warning("SQLError : DB Connection invalid!");
                return false;
            }

            return true;
        } catch (SQLException e) {
            Logger.error("SQL ERROR: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        } catch (ClassNotFoundException e) {
            Logger.error("Missing MySQL Driver: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }
    }

}
