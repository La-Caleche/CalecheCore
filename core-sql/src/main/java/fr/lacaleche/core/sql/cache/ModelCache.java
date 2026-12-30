package fr.lacaleche.core.sql.cache;

import fr.lacaleche.core.sql.model.ModelAnnotations;
import fr.lacaleche.core.sql.model.SqlModel;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The models kept in memory, table by table. Every model that is read stays, until it is told to leave. Used from any
 * thread.
 */
public final class ModelCache {

    private final Map<String, CopyOnWriteArrayList<SqlModel>> models = new ConcurrentHashMap<>();
    private final Set<Timer> expiries = ConcurrentHashMap.newKeySet();

    /** @return the models of the class's table, which change with the cache */
    @SuppressWarnings("unchecked") // A table is read as one class, or as the one a platform matches with it.
    public <T extends SqlModel> Collection<T> get(Class<T> model) {
        return (Collection<T>) Collections.unmodifiableList(this.of(ModelAnnotations.table(model)));
    }

    public boolean contains(SqlModel model) {
        return this.of(model.getEntityName()).contains(model);
    }

    /** @return false when the cache already has one equal to it, and keeps that one */
    public boolean add(SqlModel model) {
        return this.models.computeIfAbsent(model.getEntityName(), table -> new CopyOnWriteArrayList<>()).addIfAbsent(model);
    }

    /** Whether the cache has this very object, and not another one of the same row. */
    public boolean holds(SqlModel model) {
        return this.of(model.getEntityName()).stream().anyMatch(cached -> cached == model);
    }

    /** Takes this very object out without asking it: for a model that could not be read to its end. */
    public void forget(SqlModel model) {
        List<SqlModel> ofTable = this.models.get(model.getEntityName());
        if (ofTable != null) ofTable.removeIf(cached -> cached == model);
    }

    /** Takes a model out, if its {@link SqlModel#expire} allows it. */
    public void remove(SqlModel model) {
        if (!model.expire()) return;
        List<SqlModel> ofTable = this.models.get(model.getEntityName());
        if (ofTable != null) ofTable.remove(model);
    }

    /**
     * Takes a model out later, if it allows it then.
     *
     * @param time in milliseconds
     * @return what {@link #cancel} takes
     */
    public Timer expireIn(SqlModel model, long time) {
        Timer expiry = new Timer("sql-expiry", true);
        this.expiries.add(expiry);
        expiry.schedule(new TimerTask() {
            @Override
            public void run() {
                ModelCache.this.cancel(expiry);
                ModelCache.this.remove(model);
            }
        }, time);
        return expiry;
    }

    /** @param expiry null when there is none */
    public void cancel(Timer expiry) {
        if (expiry == null) return;
        expiry.cancel();
        this.expiries.remove(expiry);
    }

    /** Asks each model to leave, then empties the cache of those that would stay too. */
    public void clear() {
        this.expiries.forEach(Timer::cancel);
        this.expiries.clear();
        this.models.values().stream().flatMap(List::stream).toList().forEach(this::remove);
        this.models.clear();
    }

    private List<SqlModel> of(String table) {
        List<SqlModel> ofTable = this.models.get(table);
        return ofTable == null ? List.of() : ofTable;
    }
}
