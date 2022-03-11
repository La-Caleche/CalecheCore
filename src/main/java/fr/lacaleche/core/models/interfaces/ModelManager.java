package fr.lacaleche.core.models.interfaces;

import fr.lacaleche.core.models.Model;

import java.util.Collection;

public interface ModelManager {

    public boolean insert(Model model);

    public boolean delete(Model model);

    public <T> Collection<T> get(Class<T> modelClass);

}
