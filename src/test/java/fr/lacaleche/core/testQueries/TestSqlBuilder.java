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
import java.util.Arrays;
import java.util.UUID;

public class TestSqlBuilder {

    public static void main(String[] args) throws IOException, SQLException {
        CalecheCore core = CalecheCore.get();
        core.setDatabase(new SqlDatabaseImpl());

        if (core.<SqlDatabase>getDatabase().openConnection()) {
            Logger.info("Mysql connection initialized");
        } else {
            Logger.err("Mysql connection failed");
        }

        SimpleQuery<Object> query = new SimpleQuery<>(core.<SqlDatabase>getDatabase().getDatastore());
//        SimpleQueryBuilder<Object> builder = new SimpleQueryBuilder<>(query, "SELECT * FROM translations WHERE id IN (5, 6, 7, 8, 9, 10, 17, 18, 19, 20, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 53, 54, 56)");
        SelectQueryBuilder<Object> builder = new SelectQueryBuilder<>(query);
        builder.select("*").from("translations").whereIn(new WhereIn("id", Arrays.asList(5, 6, 7, 8, 9, 10, 17, 18, 19, 20, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 53, 54, 56)));

//        builder.select("*").from("clients").where(new Where("uuid", UUID.fromString("973576cf-90b0-4137-8fcd-00e41fa2f562")));
//        builder.select(new Selector("source"), new Selector("size")).from("torrents").groupBy(new Selector("source")).order(new Order("size", Order.Direction.ASC)).limit(10);
//        builder.update("comments").set(new Update("comment", "New content for the comment")).where(new Where("user_id", 1), new Where("movie_id", 53));
//        builder.insert(new Insert("user_id", 1), new Insert("movie_id", 53), new Insert("comment", "This is a new comment for this movie !")).into("comments");

        Logger.info(builder.build());
        ResultSet set = builder.execute();

        while (set.next()) {
            Logger.info(set.getString(4));
        }

        builder.close();

        if (core.<SqlDatabase>getDatabase().closeConnection(true)) {
            Logger.info("Mysql connection closed");
        } else {
            Logger.err("Mysql connection failed");
        }
    }

}
