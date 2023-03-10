package fr.lacaleche.core.databases.mysql;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.morph.DatastoreImpl;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Timer;
import java.util.TimerTask;

public class SqlDatabaseImpl implements SqlDatabase {

    private static final int REFRESH_TIME = 5 * 60 * 1000;

    private Connection connection;
    private Timer timerConnection;
    private final Datastore datastore;

    public SqlDatabaseImpl() {
        this.datastore = new DatastoreImpl(this);
    }

    @Override
    public String getName() {
        CalecheCore core = CalecheCore.get();
        Config config = core.getConfig();
        return config.getString("sql.database");
    }

    @Override
    public boolean openConnection() {
        try {
            if (this.connection != null && !this.connection.isClosed()) return false;
        } catch (SQLException e) {
            Logger.err("SQL ERROR: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }

        if (!this.connect()) return false;

        if (this.timerConnection == null) {
            this.timerConnection = new Timer();
            this.timerConnection.schedule(new TimerTask() {
                public void run() {
                    refreshConnection();
                }
            }, REFRESH_TIME, REFRESH_TIME);
        }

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
            this.connection.close();
            if (systemExit)
                this.timerConnection.cancel();
            return true;
        } catch (Exception e) {
            Logger.err("Erreur à la fermeture des connexions SQL:" + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }
    }

    @Override
    public Datastore getDatastore() {
        return this.datastore;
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
        CalecheCore core = CalecheCore.get();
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
