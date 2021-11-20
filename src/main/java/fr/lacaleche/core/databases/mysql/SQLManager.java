package fr.lacaleche.core.databases.mysql;

import com.mysql.jdbc.PreparedStatement;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.sql.*;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Manager that manage SQL connection for Aldostra
 * <p>
 * needCommit define if server need to commit data to the DB
 * timerCommit timer who regulary commit DB if needCommit is set to true. Otherwise wait next cycle
 *
 * @author Malo ALLAIN
 * @since 2.0.0
 */
public class SQLManager {

    public static Connection connection;

    private static Timer timerConnection;

    private static final int REFRESH_TIME = 5 * 60 * 1000;
    
    protected static final String HOST;
    protected static final String USER;
    protected static final String PASS;
    private static final String DB;
    
    static {
        Config apiConfig = CalecheCore.get().getConfig();

        HOST = apiConfig.getString("msql.host");
        USER = apiConfig.getString("msql.username");
        PASS = apiConfig.getString("msql.password");
        DB = apiConfig.getString("msql.db");
    }


    /**
     * Init connection with DB before every request
     *
     * @return true or false depends on connection result
     * @since 2.0.0
     */
    public static boolean setupConnection() {
        if (openConnection()) {
            timerConnection = new Timer();
            timerConnection.schedule(new TimerTask() {
                public void run() {
                    refreshConnection();
                }
            }, REFRESH_TIME, REFRESH_TIME);

            return true;
        }
        return false;
    }

    /**
     * Open SQL Connection to database
     *
     * @since 2.0.0
     *
     * @return If connection is properly opened or not
     * */
    public static boolean openConnection() {
        try {
            connection = DriverManager.getConnection(String.format("jdbc:mysql://%s/%s?useSSL=false", HOST, DB), USER, PASS);

            if (!connection.isValid(1000)) {
                Logger.err("SQLError : DB Connection invalid!");
                return false;
            }

            return true;
        } catch (SQLException e) {
            Logger.err("SQL ERROR: " + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }
    }

    /**
     * Effectue une transaction MySQL pour exécuter la requete.
     * ATTENTION aux INJECTIONS. Passez par un PreparedStatement (voir newTransact)
     *
     * @param query Query to be executed
     * @param dbCon Connection where query will be executed
     * @return Result of the query
     * @since 2.0.0
     */
    public synchronized static ResultSet executeQuery(String query, Connection dbCon) throws SQLException {
        Statement stat = dbCon.createStatement();
        ResultSet RS = stat.executeQuery(query);
        stat.setQueryTimeout(300);
        return RS;
    }


    /**
     * Prepared Statement to break injection
     *
     * @param baseQuery Query to be executed, put '?' to define variables
     * @param dbCon     Connection where query will be executed
     * @return return a prepared statement for the specified query
     * @since 2.0.0
     */
    public synchronized static PreparedStatement newTransact(String baseQuery, Connection dbCon) throws SQLException {
        return (PreparedStatement) dbCon.prepareStatement(baseQuery);
    }

    /**
     * Prepared Statement to break injection
     *
     * @param baseQuery Query to be executed, put '?' to define variables
     * @param dbCon     Connection where query will be executed
     * @param statements  statement return result
     * @return return a prepared statement for the specified query
     * @since 2.0.0
     */
    public synchronized static PreparedStatement newTransact(String baseQuery, Connection dbCon, int statements) throws SQLException {
        return (PreparedStatement) dbCon.prepareStatement(baseQuery, statements);
    }


    /**
     * Refresh SQL connection when needed
     *
     * @since 2.0.0
     * */
    public synchronized static void refreshConnection() {
        try {
            if (!connection.isClosed()) {
                closeConnections(false);
                openConnection();
            } else openConnection();
        } catch (SQLException e) {
            Logger.err("SQL ERROR:" + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
        }
    }

    /**
     * Close ResultSet after getting informations on it
     *
     * @param rs resultset to be closed
     * @since 2.0.0
     */
    public static void closeResultSet(ResultSet rs) {
        try {
            rs.close();
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }


    /**
     * Clean memory after PreparedStatement has passed (or no longer usefull)
     *
     * @param p PreparedStatement to be closed
     * @since 2.0.0
     */
    public static void closePreparedStatement(PreparedStatement p) {
        try {
            p.clearParameters();
            p.close();
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }

    /**
     * Close all connections.
     *
     * @since 2.7.1
     *
     * @return true if the connection was successfully closed, or false if an error occured
     */
    public synchronized static boolean closeConnections() {
        return closeConnections(true);
    }

    /**
     * Close all connections.
     *
     * @since 2.0.0
     * @param systemExit does the connection need to close the timerConnection.
     *
     * @return true if the connection was successfully closed, or false if an error occured
     */
    public synchronized static boolean closeConnections(boolean systemExit) {
        try {
            connection.close();
            if (systemExit)
                timerConnection.cancel();
            return true;
        } catch (Exception e) {
            Logger.err("Erreur à la fermeture des connexions SQL:" + e.getMessage());
            SentryAPIImpl.getInstance().captureException(e);
            return false;
        }
    }
    
    public static String getDB() {
        return DB;
    }
}
