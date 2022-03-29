package fr.lacaleche.core.databases.mysql.models;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.utils.Token;

public class SqlModel implements ISqlModel {

    private Token cacheExpirationToken;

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

    @Override
    public void setCacheExpirationToken(Token token) {
        this.cacheExpirationToken = token;
    }

    @Override
    public Token cacheExpirationToken() {
        return this.cacheExpirationToken;
    }

    @Override
    public void cancelExpiration() {
        CalecheCore.get().getModelManager().cancelCacheExpiration(this);
    }

    @Override
    public void expireIn(long time) {
        CalecheCore.get().getModelManager().expireIn(this, time);
    }

    @Override
    public void expireNow() {
        CalecheCore.get().getModelManager().expireNow(this);
    }
}
