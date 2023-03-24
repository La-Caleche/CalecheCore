package fr.lacaleche.core.databases.mysql.models.interfaces;

import fr.lacaleche.core.databases.generic.interfaces.Model;

public interface ISqlModel extends Model {

    int getId();

    void loaded();

    void delete();

}
