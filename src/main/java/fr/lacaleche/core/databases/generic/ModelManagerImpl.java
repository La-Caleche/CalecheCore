package fr.lacaleche.core.databases.generic;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.Token;

import javax.xml.datatype.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

public class ModelManagerImpl implements ModelManager {

    private static ModelManager instance;

    private final Map<Class<? extends Model>, List<Model>> models;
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

        Class<? extends Model> modelClass = model.getClass();
        List<Model> modelList = this.models.getOrDefault(modelClass, new ArrayList<>());
        modelList.add(model);
        return this.models.put(modelClass, modelList) != null;
    }

    @Override
    public boolean delete(Model model) {
        if (model == null) return false;

        Class<? extends Model> modelClass = model.getClass();
        List<Model> modelList = this.models.getOrDefault(modelClass, new ArrayList<>());
        modelList.remove(model);
        return this.models.put(modelClass, modelList) != null;
    }

    @Override
    public <T> Collection<T> get(Class<T> modelClass) {
        return (Collection<T>) this.models.getOrDefault(modelClass, new ArrayList<>());
    }

    @Override
    public void cancelCacheExpiration(Model model) {
        if (model == null) return;

        Token expirationToken = model.cacheExpirationToken();
        if (expirationToken == null) return;

        Timer timer = this.expirationTimers.get(expirationToken);
        if (timer == null) return;

        timer.cancel();
        this.expirationTimers.remove(expirationToken);
    }

    @Override
    public void expireIn(Model model, long time) {
        Token expirationToken = new Token();
        Timer timer = new Timer();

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

}
