package fr.lacaleche.core.databases.mysql.models;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.*;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.models.packets.ModelDestroyedPacket;
import fr.lacaleche.core.databases.mysql.models.packets.ModelInsertedPacket;
import fr.lacaleche.core.databases.mysql.models.packets.ModelSavedPacket;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.queries.RefreshModelQuery;
import fr.lacaleche.core.logs.LogsImpl;
import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import org.joor.Reflect;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Serializer(variables = {"id"})
public class SqlModel implements ISqlModel {

    private Token cacheExpirationToken;

    private Map<String, Object> cachedValues;

    private boolean waitBeforeSave = false;

    @Id
    private int id;

    @Property
    @NoCache
    private LocalDateTime createdAt;

    @Property
    @NoCache
    private LocalDateTime updatedAt;

    public SqlModel() {
        this.cachedValues = new HashMap<>();
    }

    @Override
    public void cache() {
        final Core core = Core.get();
        if (core.getModelManager().get(this.getEntityName()).contains(this)) return;
        core.getModelManager().insert(this);
        this.cacheValues();
    }

    @Override
    public void waitBeforeSave() {
        this.waitBeforeSave = true;
    }

    @Override
    public void save() {
        if (this.waitBeforeSave) return;
        if (this.getEntity().updateLocked()) return;
        if (Core.get().isMainThread())
            Logger.warning("You are trying to save a model in the main thread, this is not recommended");

        final Core core = Core.get();

        if (this.getUpdatedValues().isEmpty()) {
            Logger.debugDev("Nothing to update for " + this.getClass().getSimpleName() + " #" + this.getId());
            return;
        }

        core.<SqlDatabase>getDatabase().getDatastore().save(this);
        if (core.getPacketManager() != null)
            core.getPacketManager().publish(new ModelSavedPacket(this), core.conf().getMainRedisChannel());
    }

    @Override
    public void save(boolean force) {
        if (force) waitBeforeSave = false;
        this.save();
    }

    @Override
    public void insert() {
        if (Core.get().isMainThread())
            Logger.warning("You are trying to insert a model in the main thread, this is not recommended");

        final Core core = Core.get();
        core.<SqlDatabase>getDatabase().getDatastore().insert(List.of(this));
        if (core.getPacketManager() != null)
            core.getPacketManager().publish(new ModelInsertedPacket(this), core.conf().getMainRedisChannel());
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
        if (this.getEntity().deleteLocked()) return;
        if (Core.get().isMainThread())
            Logger.warning("You are trying to delete a model in the main thread, this is not recommended");

        final Core core = Core.get();
        core.<SqlDatabase>getDatabase().getDatastore().delete(this);
        core.getModelManager().delete(this);
        if (core.getPacketManager() != null)
            core.getPacketManager().publish(new ModelDestroyedPacket(this), core.conf().getMainRedisChannel());
    }

    @Override
    public void saved() {
        if (!this.getEntity().logLocked())
            new LogsImpl("Update %s".formatted(this.getClass().getSimpleName()), this.buildUpdatedValues(this.getUpdatedValues()).toString());

        this.refreshCachedValues();
        this.cache();
    }

    @Override
    public void inserted() {
        if (!this.getEntity().logLocked())
            new LogsImpl("Insert %s".formatted(this.getClass().getSimpleName()), this.buildInsertDestroy().toString());
        this.refresh();
        this.cache();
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
    public void loaded() {
    }

    @Override
    public boolean valid() {
        return true;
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
            for (final Class<?> i : clazz.getInterfaces()) {
                entity = this.getEntity(i);
                if (entity != null) break;
            }
        }

        return entity;
    }

    private List<Field> getAnnotatedFields(Class<?> clazz) {
        final List<Class<? extends Annotation>> annotations = List.of(Property.class, BelongsTo.class, HasMany.class, HasOne.class);
        final List<Field> fields = Arrays.stream(clazz.getDeclaredFields()).filter((f) -> annotations.stream().anyMatch(f::isAnnotationPresent)).filter(f -> !f.isAnnotationPresent(NoCache.class)).collect(Collectors.toList());

        if (clazz.getSuperclass() != null) {
            fields.addAll(this.getAnnotatedFields(clazz.getSuperclass()));
        }

        for (final Class<?> i : clazz.getInterfaces()) {
            fields.addAll(this.getAnnotatedFields(i));
        }

        return fields;
    }

    private Map<String, IPair<Object, Object>> getUpdatedValues() {
        final Map<String, IPair<Object, Object>> updatedValues = new HashMap<>();

        final Reflect reflect = Reflect.on(this);
        final Map<String, Object> cachedValues = this.cachedValues;

        cachedValues.forEach((s, o) -> {
            if (s.equals("id")) return;
            final Object value = reflect.get(s);
            if (value == null && o == null) return;
            if (value == null || o == null || !reflect.get(s).equals(o)) {
                updatedValues.put(s, new Pair<>(o, reflect.get(s)));
            }
        });

        return updatedValues;
    }

    private JsonNode buildUpdatedValues(Map<String, IPair<Object, Object>> updatedValues) {
        final ObjectNode node = new ObjectMapper().createObjectNode();

        node.put("id", this.getId());
        updatedValues.forEach((s, pair) -> {
            final ObjectNode pairNode = new ObjectMapper().createObjectNode();
            pairNode.put("before", pair.getLeft() == null ? "NULL" : pair.getLeft().toString());
            pairNode.put("after", pair.getRight() == null ? "NULL" : pair.getRight().toString());
            node.set(s, pairNode);
        });

        return node;
    }

    private JsonNode buildInsertDestroy() {
        final ObjectNode node = new ObjectMapper().createObjectNode();
        node.put("id", this.getId());
        return node;
    }

    private void refreshCachedValues() {
        final Map<String, IPair<Object, Object>> updatedValues = this.getUpdatedValues();
        updatedValues.forEach((s, pair) -> this.cachedValues.put(s, pair.getRight()));
    }

    private void cacheValues() {
        final Reflect reflect = Reflect.on(this);
        this.getAnnotatedFields(this.getClass()).forEach((f) -> cachedValues.put(f.getName(), reflect.get(f.getName())));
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
