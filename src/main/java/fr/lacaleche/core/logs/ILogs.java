package fr.lacaleche.core.logs;

import fr.lacaleche.core.databases.mysql.models.annotations.Entity;

@Entity(value = "logs", logLocked = true, updateLocked = true, deleteLocked = true)
public interface ILogs {

    String getSource();

    void setSource(String source);

    String getData();

    void setData(String data);
}
