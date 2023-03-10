package fr.lacaleche.core.databases.mysql.models;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.events.ModelCreatedEvent;
import fr.lacaleche.core.databases.mysql.models.events.ModelSavedEvent;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.models.packets.ModelCreatedPacket;
import fr.lacaleche.core.databases.mysql.models.packets.ModelSavedPacket;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.queries.RefreshModelQuery;
import fr.lacaleche.core.utils.Token;

public class SqlModel implements ISqlModel {

    private Token cacheExpirationToken;

    @Id
    private int id;

    @Override
    public void save() {
        CalecheCore.get().<SqlDatabase>getDatabase().getDatastore().save(this);
        CalecheCore.get().getPacketManager().publish(new ModelSavedPacket(this));
    }

    @Override
    public void insert() {
        CalecheCore.get().getModelManager().insert(this);
        CalecheCore.get().getPacketManager().publish(new ModelCreatedPacket(this));
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void loaded() {}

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

    @Override
    public void refresh() {
        new RefreshModelQuery<>(this, CalecheCore.get().<SqlDatabase>getDatabase().getDatastore(), this, (sqlBuilder) -> sqlBuilder.where(new Where("id", this.getId())));
    }
}
