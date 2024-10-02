package fr.lacaleche.core.databases.generic;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.utils.Token;

import java.util.*;

public class ModelManagerImpl implements ModelManager {

    private static ModelManager instance;

    private final Map<String, List<Model>> models;
    private final Map<Token, Timer> expirationTimers;

    public ModelManagerImpl() {
        instance = this;
        this.models = new HashMap<>();
        this.expirationTimers = new HashMap<>();
    }

    public static ModelManager getInstance() {
        if (instance == null) {
            instance = new ModelManagerImpl();
        }
        return instance;
    }

    @Override
    public boolean insert(Model model) {
        if (model == null) return false;

        final List<Model> modelList = this.models.getOrDefault(model.getEntityName(), new ArrayList<>());
        modelList.add(model);
        return this.models.put(model.getEntityName(), modelList) != null;
    }

    @Override
    public boolean delete(Model model) {
        if (model == null || !model.expire()) return false;

        final List<Model> modelList = this.models.getOrDefault(model.getEntityName(), new ArrayList<>());
        modelList.remove(model);
        return this.models.put(model.getEntityName(), modelList) != null;
    }

    @Override
    public <T extends Model> Collection<T> get(Class<T> modelClass) {
        return this.get(this.getEntity(modelClass).value());
    }

    @Override
    public <T extends Model> Collection<T> get(String entityName) {
        return (Collection<T>) this.models.getOrDefault(entityName, new ArrayList<>());
    }

    @Override
    public void cancelCacheExpiration(Model model) {
        if (model == null) return;

        final Token expirationToken = model.cacheExpirationToken();
        if (expirationToken == null) return;

        final Timer timer = this.expirationTimers.get(expirationToken);
        if (timer == null) return;

        timer.cancel();
        this.expirationTimers.remove(expirationToken);
    }

    @Override
    public void expireIn(Model model, long time) {
        final Token expirationToken = new Token();
        final Timer timer = new Timer();

        model.setCacheExpirationToken(expirationToken);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                delete(model);
            }
        }, time);

        this.expirationTimers.put(expirationToken, timer);
    }

    @Override
    public void expireNow(Model model) {
        this.delete(model);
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

    @Override
    public void flushCache() {
        final List<Model> toFlush = this.models.values().stream().flatMap(Collection::stream).toList();
        toFlush.forEach(Model::expireNow);
        this.models.clear();

        this.expirationTimers.values().forEach(Timer::cancel);
        this.expirationTimers.clear();
    }
}
