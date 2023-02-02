package fr.lacaleche.core.modules.features.impl;

import fr.lacaleche.core.modules.features.interfaces.IFeatureValue;
import fr.lacaleche.core.modules.features.interfaces.IFeature;

public class FeatureValue<T> implements IFeatureValue<T> {

    private T value;
    private IFeature<T> feature;

    public FeatureValue(IFeature<T> feature, T defaultValue) {
        this.feature = feature;
        this.value = defaultValue;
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
}
