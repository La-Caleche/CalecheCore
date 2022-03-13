package fr.lacaleche.core.databases.mysql.models;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;

public class SqlModel implements ISqlModel {

    private int id;

    @Override
    public void save() {
        CalecheCore.get().getModelManager().insert(this);
        ((CalecheCore<SqlDatabase>) CalecheCore.get()).getDatabase().getDatastore().save(this);
    }

    @Override
    public int getId() {
        return id;
    }

}
