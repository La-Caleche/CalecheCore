package fr.lacaleche.core.databases.generic.interfaces;

import java.util.Collection;

public interface ModelManager<T> {

    public boolean insert(Model model);

    public boolean delete(Model model);

    public void cancelCacheExpiration(Model model);

    public <T> Collection<T> get(Class<T> modelClass);

    public void expireIn(Model model, long time);

    public void expireNow(Model model);

}
