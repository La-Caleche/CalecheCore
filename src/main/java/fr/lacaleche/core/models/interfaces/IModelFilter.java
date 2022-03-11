package fr.lacaleche.core.models.interfaces;

import java.util.function.Predicate;

public interface IModelFilter<T extends IModel> {

    public T find(Class<T> clazz, Predicate<T> predicate);

    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def);

}
