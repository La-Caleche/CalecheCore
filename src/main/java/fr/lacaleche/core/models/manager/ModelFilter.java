package fr.lacaleche.core.models.manager;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.models.interfaces.Default;
import fr.lacaleche.core.models.interfaces.IModel;
import fr.lacaleche.core.models.interfaces.IModelFilter;

import java.util.Collection;
import java.util.function.Predicate;

public class ModelFilter<T extends IModel> implements IModelFilter<T> {

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate) {
        Collection<T> findedModel = CalecheCore.get().getModelManager().get(clazz);
        T object = findedModel.stream().filter(predicate).findFirst().orElse(null);

        if (object == null) {
            object = CalecheCore.get().getDbManager().getDatastore().find(clazz).stream().filter(predicate).findFirst().orElse(null);
        }

        return object;
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def) {
        T object = find(clazz, predicate);

        if (object == null) {
            object = def.resolve();
        }

        return object;
    }

}
