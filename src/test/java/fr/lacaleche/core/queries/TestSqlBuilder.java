package fr.lacaleche.core.queries;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.SqlDatabaseImpl;
import fr.lacaleche.core.utils.logger.Logger;

import java.io.IOException;
import java.sql.SQLException;

public class TestSqlBuilder {

    public static void main(String[] args) throws IOException, SQLException {
        TestSqlBuilder test = new TestSqlBuilder();
        test.start();
        test.run();
        test.stop();
    }

    private void run() {
    }

    private void start() {
        final Core core = Core.get();
        core.setDatabase(new SqlDatabaseImpl());

        if (core.<SqlDatabase>getDatabase().openConnection()) {
            Logger.info("Mysql connection initialized");
        } else {
            Logger.error("Mysql connection failed");
        }
    }

    private void stop() {
        if (Core.get().<SqlDatabase>getDatabase().closeConnection(true)) {
            Logger.info("Mysql connection closed");
        } else {
            Logger.error("Mysql connection failed");
        }
    }

}
