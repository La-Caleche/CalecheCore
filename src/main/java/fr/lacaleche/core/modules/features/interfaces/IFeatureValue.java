package fr.lacaleche.core.modules.features.interfaces;

import java.util.List;

public interface IFeatureValue<T> {

    IFeature<T> getFeature();

    T getValue();

    void setValue(T newValue);

    Class<?> type();

    void setType(Class<?> type);

}
