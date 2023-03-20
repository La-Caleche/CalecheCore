package fr.lacaleche.core.modules;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.modules.features.impl.StoredFeature;
import fr.lacaleche.core.modules.interfaces.IFeatureManager;
import fr.lacaleche.core.modules.interfaces.FeaturePredicate;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.features.interfaces.IFeature;
import fr.lacaleche.core.utils.Logger;

import java.util.ArrayList;
import java.util.List;

public abstract class FeatureManagerImpl implements IFeatureManager {

    private IModule module;
    private final List<IFeature<?>> features;

    public FeatureManagerImpl(IModule module) {
        this.module = module;
        this.features = new ArrayList<>();
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> void registerFeature(IFeature<T> feature) {
        if (feature == null || registered(feature.name())) return;

        features.add(feature);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> void unregisterFeature(IFeature<T> feature) {
        if (feature == null || !registered(feature.name())) return;

        features.remove(feature);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public void unregisterFeature(String featureName) {
        this.unregisterFeature(this.getFeatureByName(featureName));
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> IFeature<T> getFeatureByName(String name) {
        return (IFeature<T>) features.stream()
                .filter(feature -> feature.name().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public boolean registered(String featureName) {
        return this.features.stream().filter(feature -> feature.toString().equalsIgnoreCase(featureName)).findFirst().orElse(null) != null;
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public List<IFeature<?>> getFeatures() {
        return this.features;
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> void cancelConditionnaly(Object event, IFeature<T> feature, String message, FeaturePredicate<T> predicate) {
        if (predicate.test(feature, feature.value().getValue())) {
            this.cancelEvent(event, feature, message);
        }
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> void cancelConditionnaly(Object event, IFeature<T> feature, FeaturePredicate<T> predicate) {
        this.cancelConditionnaly(event, feature, "{{feature}} is {{state}}", predicate);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> void cancelConditionnaly(Object event, String feature, String message, FeaturePredicate<T> predicate) {
        this.cancelConditionnaly(event, this.getFeatureByName(feature), message, predicate);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> void cancelConditionnaly(Object event, String feature, FeaturePredicate<T> predicate) {
        this.cancelConditionnaly(event, this.getFeatureByName(feature), "{{feature}} is {{state}}", predicate);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> void cancelEvent(Object event, String feature, String message) {
        this.cancelEvent(event, this.getFeatureByName(feature), message);
    }

    /**
     * {@inheritDoc}
     * */
    @Override
    public abstract <T> void cancelEvent(Object event, IFeature<T> feature, String message);

    /**
     * {@inheritDoc}
     * */
    @Override
    public <T> IFeature<T> searchFeature(String featureName, Object defaultValue, Class<?> type, boolean global) {
        IFeature<T> feature = new ModelFilter<StoredFeature>().findOrDefault(StoredFeature.class,
                (sf) -> sf.name().equals(featureName),
                (queryBuilder) -> {
                    queryBuilder.where(new Where("name", featureName));
                    if (!global) queryBuilder.where(new Where("host", Core.get().getHost()));
                },
                () -> new StoredFeature<>(featureName, defaultValue, type, global)
        );
        feature.setType(type);
        return feature;
    }

    protected <T> String parseMessage(Object event, IFeature<T> feature, String message) {
        String debugMessage = "[{{clazz}}] ↳ " + message;
        debugMessage = debugMessage.replace("{{clazz}}", event.getClass().getSimpleName());
        debugMessage = debugMessage.replace("{{feature}}", feature.name());
        debugMessage = debugMessage.replace("{{value}}", feature.value().toString());

        if (feature.value().getValue() instanceof Boolean value) {
            debugMessage = debugMessage.replace("{{state}}", value ? "enabled" : "disabled");
        }

        return debugMessage;
    }

}
