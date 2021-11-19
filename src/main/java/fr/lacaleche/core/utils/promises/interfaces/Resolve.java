package fr.lacaleche.core.utils.promises.interfaces;

import fr.lacaleche.core.utils.Callback;

public interface Resolve<T> extends Callback<T> {

    @Override
    void done(T resolve);
}
