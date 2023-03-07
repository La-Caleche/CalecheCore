package fr.lacaleche.core.databases.mysql;

import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;

import java.sql.Connection;

public interface SqlDatabase extends Database {

    String getName();

    boolean openConnection();

    boolean closeConnection(boolean systemExit);

    Datastore getDatastore();

    Connection getConnection();

}
