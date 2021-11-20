package fr.lacaleche.core.databases.mongodb;


import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.jyaml.Config;

public class MongoDBManager {

    protected static final String URI;
    public static final String DATABASE;


    static {
        Config apiConfig = CalecheCore.get().getConfig();

        URI = apiConfig.getString("mongodb.uri");
        DATABASE = apiConfig.getString("mongodb.db");

    }

    public static MongoClient createConnection() {
        MongoClient mongo = MongoClients.create(URI);
        return mongo;
    }
}
