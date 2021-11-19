package fr.lacaleche.core.utils.promises.interfaces;

import fr.lacaleche.core.utils.Callback;

public interface Finally<T> extends Callback<T> {

    @Override
    void done(T afinally);
}

