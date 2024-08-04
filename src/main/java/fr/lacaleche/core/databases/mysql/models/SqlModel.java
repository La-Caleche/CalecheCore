package fr.lacaleche.core.databases.mysql.models;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.models.packets.ModelDestroyedPacket;
import fr.lacaleche.core.databases.mysql.models.packets.ModelInsertedPacket;
import fr.lacaleche.core.databases.mysql.models.packets.ModelSavedPacket;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.queries.RefreshModelQuery;
import fr.lacaleche.core.logs.LogsImpl;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import org.joor.Reflect;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Serializer(variables = {"id"})
public class SqlModel implements ISqlModel {

    private Token cacheExpirationToken;

    private Map<String, Object> cachedValues;

    @Id
    private int id;

    @Property
    private LocalDateTime createdAt;

    @Property
    private LocalDateTime updatedAt;

    public SqlModel() {
        this.cachedValues = new HashMap<>();
    }

    @Override
    public void cache() {
        Core core = Core.get();
        if (core.getModelManager().get(this.getEntityName()).contains(this)) return;
        core.getModelManager().insert(this);
    }

    @Override
    public void save() {
        if (this.getEntity().updateLocked()) return ;
        if (Core.get().isMainThread()) Logger.warn("You are trying to save a model in the main thread, this is not recommended");

        Core core = Core.get();

        if (this.getUpdatedValues().isEmpty()) {
            Logger.customDebugWCheck("Nothing to update for " + this.getClass().getSimpleName() + " #" + this.getId());
            return;
        }

        core.<SqlDatabase>getDatabase().getDatastore().save(this);
        if (core.getPacketManager() != null) core.getPacketManager().publish(new ModelSavedPacket(this), core.getMainRedisChannel());
    }

    @Override
    public void insert() {
        if (Core.get().isMainThread()) Logger.warn("You are trying to insert a model in the main thread, this is not recommended");

        Core core = Core.get();
        core.<SqlDatabase>getDatabase().getDatastore().insert(List.of(this));
        if (core.getPacketManager() != null) core.getPacketManager().publish(new ModelInsertedPacket(this), core.getMainRedisChannel());
    }

    @Override
    public void insertOrSave() {
        if (this.getId() == 0) {
            this.insert();
        } else {
            this.save();
        }
    }

    @Override
    public void delete() {
        if (this.getEntity().deleteLocked()) return ;
        if (Core.get().isMainThread()) Logger.warn("You are trying to delete a model in the main thread, this is not recommended");

        Core core = Core.get();
        core.<SqlDatabase>getDatabase().getDatastore().delete(this);
        core.getModelManager().delete(this);
        if (core.getPacketManager() != null) core.getPacketManager().publish(new ModelDestroyedPacket(this), core.getMainRedisChannel());
    }

    @Override
    public void saved() {
        if (!this.getEntity().logLocked())
            new LogsImpl("Update %s".formatted(this.getClass().getSimpleName()), this.buildUpdatedValues(this.getUpdatedValues()).toString());

        this.refreshCachedValues();
    }

    @Override
    public void inserted() {
        if (!this.getEntity().logLocked())
            new LogsImpl("Insert %s".formatted(this.getClass().getSimpleName()), this.buildInsertDestroy().toString());
    }

    @Override
    public void deleted() {
        if (!this.getEntity().logLocked())
            new LogsImpl("Delete %s".formatted(this.getClass().getSimpleName()), this.buildInsertDestroy().toString());
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void loaded() {}

    @Override
    public boolean valid() { return true; }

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
    public boolean expire() {
        return true;
    }

    @Override
    public void refresh() {
        new RefreshModelQuery<>(this, Core.get().<SqlDatabase>getDatabase().getDatastore(), this, (sqlBuilder) -> sqlBuilder.where(new Where("id", this.getId())));
    }

    @Override
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String getEntityName() {
        return this.getEntity().value();
    }

    private Entity getEntity() {
        return this.getEntity(this.getClass());
    }

    private Entity getEntity(Class<?> clazz) {
        Entity entity = clazz.isAnnotationPresent(Entity.class) ? clazz.getAnnotation(Entity.class) : null;

        if (entity == null && clazz.getSuperclass() != null) {
            entity = this.getEntity(clazz.getSuperclass());
        }

        if (entity == null) {
            for (Class<?> i : clazz.getInterfaces()) {
                entity = this.getEntity(i);
                if (entity != null) break;
            }
        }

        return entity;
    }

    private Map<String, IPair<Object, Object>> getUpdatedValues() {
        Map<String, IPair<Object, Object>> updatedValues = new HashMap<>();

        Reflect reflect = Reflect.on(this);
        Map<String, Object> cachedValues = this.cachedValues;

        cachedValues.forEach((s, o) -> {
            if (s.equals("id")) return ;
            if (!reflect.get(s).equals(o)) {
                updatedValues.put(s, new Pair<>(o, reflect.get(s)));
            }
        });

        return updatedValues;
    }

    private JsonNode buildUpdatedValues(Map<String, IPair<Object, Object>> updatedValues) {
        ObjectNode node = new ObjectMapper().createObjectNode();

        node.put("id", this.getId());
        updatedValues.forEach((s, pair) -> {
            ObjectNode pairNode = new ObjectMapper().createObjectNode();
            pairNode.put("before", pair.getLeft().toString());
            pairNode.put("after", pair.getRight().toString());
            node.set(s, pairNode);
        });

        return node;
    }

    private JsonNode buildInsertDestroy() {
        ObjectNode node = new ObjectMapper().createObjectNode();
        node.put("id", this.getId());
        return node;
    }

    private void refreshCachedValues() {
        Map<String, IPair<Object, Object>> updatedValues = this.getUpdatedValues();
        updatedValues.forEach((s, pair) -> this.cachedValues.put(s, pair.getRight()));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o instanceof SqlModel sqlModel) return id == sqlModel.id;
        return false;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, this.getClass().getName());
    }

}
