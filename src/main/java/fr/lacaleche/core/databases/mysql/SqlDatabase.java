package fr.lacaleche.core.databases.mysql;

import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;

import java.sql.Connection;

public interface SqlDatabase extends Database {

    public String getName();

    public boolean openConnection();

    public boolean closeConnection(boolean systemExit);

    public Datastore getDatastore();

    public Connection getConnection();

}
