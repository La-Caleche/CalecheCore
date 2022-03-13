package fr.lacaleche.core.databases.mongodb.models;

import dev.morphia.annotations.Id;
import dev.morphia.annotations.Property;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mongodb.MongoDatabase;
import fr.lacaleche.core.databases.mongodb.models.interfaces.IMongoModel;

public class MongoModel implements IMongoModel {

    @Id
    private String id;

    @Override
    public void save() {
        CalecheCore.get().getModelManager().insert(this);
        ((CalecheCore<MongoDatabase>) CalecheCore.get()).getDatabase().getDatastore().save(this);
    }

    @Override
    public String getId() {
        return id;
    }

}
