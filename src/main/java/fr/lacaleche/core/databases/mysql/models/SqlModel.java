package fr.lacaleche.core.databases.mysql.models;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;

public class SqlModel implements ISqlModel {

    @Id
    private int id;

    @Override
    public void save() {
        ((CalecheCore<SqlDatabase>) CalecheCore.get()).getDatabase().getDatastore().save(this);
    }

    @Override
    public void insert() {
        CalecheCore.get().getModelManager().insert(this);
    }

    @Override
    public int getId() {
        return id;
    }

}
