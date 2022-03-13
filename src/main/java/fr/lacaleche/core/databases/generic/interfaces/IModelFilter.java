package fr.lacaleche.core.databases.generic.interfaces;

import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.utils.promises.Default;

import java.util.function.Predicate;

public interface IModelFilter<T extends Model> {

    public T find(Class<T> clazz, Predicate<T> predicate);

    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def);

}
