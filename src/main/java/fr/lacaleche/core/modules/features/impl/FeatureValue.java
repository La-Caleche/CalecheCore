package fr.lacaleche.core.modules.features.impl;

import fr.lacaleche.core.modules.features.interfaces.IFeatureValue;
import fr.lacaleche.core.modules.features.interfaces.IFeature;

public class FeatureValue<T> implements IFeatureValue<T> {

    private T value;
    private IFeature<T> feature;
    private Class<?> type;

    public FeatureValue(IFeature<T> feature, T defaultValue, Class<?> type) {
        this.feature = feature;
        this.type = type;
        if (defaultValue.getClass() != type)
            throw new IllegalArgumentException("Incompatible value type for feature " + feature.name() + " : " + defaultValue.getClass().getSimpleName() + " != " + type.getSimpleName());
        this.value = defaultValue;
    }

    public FeatureValue(T defaultValue, Class<?> type) {
        this(null, defaultValue, type);
    }

    @Override
    public IFeature<T> getFeature() {
        return this.feature;
    }

    @Override
    public T getValue() {
        return this.value;
    }

    @Override
    public void setValue(T newValue) {
        this.value = newValue;
    }

    @Override
    public Class<?> type() {
        return this.type;
    }

    @Override
    public void setType(Class<?> type) {
        this.type = type;
    }

    @Override
    public IFeature<T> clone() {
        return (IFeature<T>) new FeatureValue<>(this.value, this.type);
    }
}
