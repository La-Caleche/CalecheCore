package fr.lacaleche.core.databases.generic.interfaces;

import java.util.Collection;

public interface ModelManager<T> {

    public boolean insert(Model model);

    public boolean delete(Model model);

    public <T> Collection<T> get(Class<T> modelClass);

}
