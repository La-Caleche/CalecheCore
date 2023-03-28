package fr.lacaleche.core.modules.features.impl;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.models.annotations.HasOne;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.modules.features.interfaces.IFeatureValue;
import fr.lacaleche.core.modules.features.interfaces.IStoredFeature;
import fr.lacaleche.core.modules.features.interfaces.IStoredFeatureValue;
import fr.lacaleche.core.utils.Logger;

public class StoredFeature<T> extends SqlModel implements IStoredFeature<T> {

    @Property
    private final String name;

    @HasOne(clazz = StoredFeatureValue.class, field = "feature_id")
    private StoredFeatureValue<T> value;

    @Property
    private final String host;

    public StoredFeature(String name, T defaultValue, Class<?> type, boolean global) {
        super();

        this.name = name;
        this.host = global ? null : Core.get().getHost();

        this.insertOrSave();
        this.cache();

        this.value = new StoredFeatureValue<>(this, defaultValue, type);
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
    public void setValue(T newValue) {
        this.value.setValue(newValue);
    }

    @Override
    public void setType(Class<?> type) {
        this.value.setType(type);
    }

    @Override
    public String toString() {
        return "StoredFeature { id='%d', name='%s', value='%s', host='%s', global='%b' }".formatted(this.getId(), this.name, this.value, this.host, this.host == null);
    }
}