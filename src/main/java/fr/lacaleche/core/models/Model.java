package fr.lacaleche.core.models;

import dev.morphia.annotations.Id;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.models.interfaces.IModel;

public class Model implements IModel {

    @Id
    private String id;

    @Override
    public void save() {
        CalecheCore.get().getModelManager().insert(this);
        CalecheCore.get().getDbManager().getDatastore().save(this);
    }

    @Override
    public String getId() {
        return id;
    }

}
