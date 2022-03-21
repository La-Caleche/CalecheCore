package fr.lacaleche.core.testQueries;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.SqlDatabaseImpl;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SimpleQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.*;
import fr.lacaleche.core.databases.mysql.morph.queries.SelectQuery;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import fr.lacaleche.core.utils.Logger;

import java.io.IOException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class TestSqlBuilder {

    public static void main(String[] args) throws IOException, SQLException {
        CalecheCore<SqlDatabase> core = CalecheCore.get();
        core.setDatabase(new SqlDatabaseImpl());

        if (core.getDatabase().openConnection()) {
            Logger.info("Mysql connection initialized");
        } else {
            Logger.err("Mysql connection failed");
        }

        SimpleQuery<Object> query = new SimpleQuery<>(core.getDatabase().getDatastore());
        SimpleQueryBuilder<Object> builder = new SimpleQueryBuilder<>(query, "");

//        builder.select("*").from("clients").where(new Where("uuid", UUID.fromString("973576cf-90b0-4137-8fcd-00e41fa2f562")));
//        builder.select(new Selector("source"), new Selector("size")).from("torrents").groupBy(new Selector("source")).order(new Order("size", Order.Direction.ASC)).limit(10);
//        builder.update("comments").set(new Update("comment", "New content for the comment")).where(new Where("user_id", 1), new Where("movie_id", 53));
//        builder.insert(new Insert("user_id", 1), new Insert("movie_id", 53), new Insert("comment", "This is a new comment for this movie !")).into("comments");

        ResultSet set = builder.execute();

        while (set.next()) {
            Logger.info(set.getString("uuid"));
        }

        builder.close();

        if (core.getDatabase().closeConnection(true)) {
            Logger.info("Mysql connection closed");
        } else {
            Logger.err("Mysql connection failed");
        }
    }

}
