package fr.lacaleche.core.databases.mysql.interfaces;

import java.sql.ResultSet;
import java.sql.SQLException;

public interface DbObject {

    void load(ResultSet set) throws SQLException;

    String toString();

}
