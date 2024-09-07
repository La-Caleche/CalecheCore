package fr.lacaleche.core.databases.generic.interfaces;

import fr.lacaleche.core.utils.Token;

import java.sql.SQLIntegrityConstraintViolationException;

public interface Model {

    String getEntityName();

    void waitBeforeSave();

    void save();

    void save(boolean force);

    void insert();

    void insertOrSave();

    void cache();

    void delete();

    Token cacheExpirationToken();

    void setCacheExpirationToken(Token token);

    void cancelExpiration();

    void expireIn(long time);

    void expireNow();

    boolean expire();

    void refresh();

    void saved();

    void inserted();

    void deleted();

}
