package fr.lacaleche.core;

import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.SqlDatabaseImpl;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.utils.Logger;
import org.apache.logging.log4j.LogManager;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;
import java.util.UUID;

public class GenerateMassiveUUIDSql {

    public static void main(String[] args) throws IOException, SQLException {
        CalecheCore core = CalecheCore.get();
        core.setDatabase(new SqlDatabaseImpl());

        if (core.<SqlDatabase>getDatabase().openConnection()) {
            Logger.info("Mysql connection initialized");
        } else {
            Logger.err("Mysql connection failed");
        }

        for (int i = 0; i < 8896; i++) {
            UUID uuid = UUID.randomUUID();
            PreparedStatement statement = core.<SqlDatabase>getDatabase().getConnection().prepareStatement("INSERT INTO `clients` (uuid) VALUES (?)", Statement.RETURN_GENERATED_KEYS);
            statement.setString(1, uuid.toString());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Insert failed, no rows affected.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Logger.info("Inserted id: %d with uuid %s".formatted(generatedKeys.getInt(1), uuid.toString()));
                } else {
                    throw new SQLException("Insert failed, no ID obtained.");
                }
            }

            statement.close();
        }

        if (core.<SqlDatabase>getDatabase().closeConnection(true)) {
            Logger.info("Mysql connection closed");
        } else {
            Logger.err("Mysql connection failed");
        }
    }

}
