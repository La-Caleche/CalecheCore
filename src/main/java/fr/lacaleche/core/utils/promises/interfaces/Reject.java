package fr.lacaleche.core.utils.promises.interfaces;

import fr.lacaleche.core.utils.Callback;

public interface Reject<T> extends Callback<T> {
    @Override
    void done(T reject);
}
