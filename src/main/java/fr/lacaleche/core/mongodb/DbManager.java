package fr.lacaleche.core.mongodb;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoDatabase;
import dev.morphia.Datastore;

public interface DbManager {

    public MongoClient getClient();

    public boolean openClient(ClassLoader classLoader);

    public void closeClient();

    public MongoDatabase getDatabase();

    public Datastore getDatastore();

}
