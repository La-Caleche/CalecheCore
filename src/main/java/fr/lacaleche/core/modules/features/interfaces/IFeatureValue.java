package fr.lacaleche.core.modules.features.interfaces;

public interface IFeatureValue<T> {

    IFeature<T> getFeature();

    T getValue();

    void setValue(T newValue);

    Class<?> type();

    void setType(Class<?> type);

    IFeature<T> clone();

}
