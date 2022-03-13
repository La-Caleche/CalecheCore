package fr.lacaleche.core.databases.generic;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mongodb.models.MongoModel;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;

import java.util.*;

public class ModelManagerImpl<T> implements ModelManager<T> {

    private static ModelManager instance;

    private Map<Class<? extends Model>, List<Model>> models;

    public ModelManagerImpl() {
        instance = this;
        this.models = new HashMap<>();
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

}
