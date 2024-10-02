package fr.lacaleche.core.databases.generic.interfaces;

import java.util.Collection;

public interface ModelManager {

    boolean insert(Model model);

    boolean delete(Model model);

    void cancelCacheExpiration(Model model);

    <T extends Model> Collection<T> get(String entityName);

    <T extends Model> Collection<T> get(Class<T> modelClass);

    void expireIn(Model model, long time);

    void expireNow(Model model);

    void flushCache();

}
