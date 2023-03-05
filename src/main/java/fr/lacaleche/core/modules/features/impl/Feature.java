package fr.lacaleche.core.modules.features.impl;

import fr.lacaleche.core.modules.features.interfaces.IFeatureValue;
import fr.lacaleche.core.modules.features.interfaces.IFeature;

public class Feature<T> implements IFeature<T> {

    private final String name;
    private IFeatureValue<T> value;

    public Feature(String name, T defaultValue, Class<?> type) {
        this.name = name;
        this.value = new FeatureValue<>(this, defaultValue, type);
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public IFeatureValue<T> value() {
        return this.value;
    }

    @Override
    public void setValue(T value) {
        this.value.setValue(value);
    }

    @Override
    public void setType(Class<?> type) {
        this.value.setType(type);
    }
}
