package fr.lacaleche.core.modules.features.interfaces;

public interface IFeature<T> {

    String name();

    IFeatureValue<T> value();

    void setValue(T newValue);

    void setType(Class<?> type);

}
