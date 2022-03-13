package fr.lacaleche.core.databases.mongodb;

import com.mongodb.client.MongoClient;
import dev.morphia.Datastore;
import fr.lacaleche.core.databases.generic.interfaces.Database;

public interface MongoDatabase extends Database {

    public MongoClient getClient();

    public com.mongodb.client.MongoDatabase getDatabase();

    public boolean openClient(ClassLoader classLoader);

    public void closeClient();

    public Datastore getDatastore();

}
