package fr.lacaleche.core.databases.mysql.models;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.models.packets.ModelDestroyedPacket;
import fr.lacaleche.core.databases.mysql.models.packets.ModelInsertedPacket;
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
        Core core = Core.get();
        core.<SqlDatabase>getDatabase().getDatastore().save(this);
        if (core.getPacketManager() != null) core.getPacketManager().publish(new ModelSavedPacket(this), core.getMainRedisChannel());
    }

    @Override
    public void insert() {
        Core core = Core.get();
        core.getModelManager().insert(this);
        if (core.getPacketManager() != null) core.getPacketManager().publish(new ModelInsertedPacket(this), core.getMainRedisChannel());
    }

    @Override
    public void delete() {
        Core core = Core.get();
        core.<SqlDatabase>getDatabase().getDatastore().delete(this);
        core.getModelManager().delete(this);
        if (core.getPacketManager() != null) core.getPacketManager().publish(new ModelDestroyedPacket(this), core.getMainRedisChannel());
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
        Core.get().getModelManager().cancelCacheExpiration(this);
    }

    @Override
    public void expireIn(long time) {
        Core.get().getModelManager().expireIn(this, time);
    }

    @Override
    public void expireNow() {
        Core.get().getModelManager().expireNow(this);
    }

    @Override
    public void refresh() {
        new RefreshModelQuery<>(this, Core.get().<SqlDatabase>getDatabase().getDatastore(), this, (sqlBuilder) -> sqlBuilder.where(new Where("id", this.getId())));
    }
}
