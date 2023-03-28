package fr.lacaleche.core.databases.mysql.models.interfaces;

import fr.lacaleche.core.databases.generic.interfaces.Model;

import java.sql.Timestamp;
import java.util.Map;

public interface ISqlModel extends Model {

    int getId();

    void loaded();

    Timestamp getCreatedAt();

    Timestamp getUpdatedAt();

}
