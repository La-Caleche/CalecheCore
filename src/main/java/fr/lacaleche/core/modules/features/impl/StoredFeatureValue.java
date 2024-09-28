package fr.lacaleche.core.modules.features.impl;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.modules.features.interfaces.IFeature;
import fr.lacaleche.core.modules.features.interfaces.IFeatureValue;
import fr.lacaleche.core.modules.features.interfaces.IStoredFeatureValue;

public class StoredFeatureValue<T> extends SqlModel implements IStoredFeatureValue<T> {

    @Property(column = "feature_value")
    private T value;

    @BelongsTo(column = "feature_id")
    private StoredFeature<T> feature;

    private Class<?> type;

    public StoredFeatureValue(StoredFeature<T> feature, T value, Class<?> type) {
        super();

        this.feature = feature;

        this.type = type;
        if (value.getClass() != type)
            throw new IllegalArgumentException("Incompatible value type for feature " + feature.name() + " : " + value.getClass().getSimpleName() + " != " + type.getSimpleName());
        this.value = value;

        this.insertOrSave();
    }

    public StoredFeatureValue(T value, Class<?> type) {
        super();
        this.type = type;
        if (value.getClass() != type)
            throw new IllegalArgumentException("Incompatible value type for feature " + feature.name() + " : " + value.getClass().getSimpleName() + " != " + type.getSimpleName());
        this.value = value;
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
        this.save();
    }

    @Override
    public void setType(Class<?> type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "StoredFeatureValue { id='%d', value='%s' }".formatted(this.getId(), this.value);
    }

    @Override
    public Class<?> type() {
        return this.type;
    }

    @Override
    public IFeatureValue<T> copyWith(T value) {
        return new StoredFeatureValue<>(value, this.type);
    }
}
