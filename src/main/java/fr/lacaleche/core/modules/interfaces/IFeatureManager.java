package fr.lacaleche.core.modules.interfaces;

import fr.lacaleche.core.modules.features.interfaces.IFeature;

import java.util.List;

public interface IFeatureManager {

    /**
     * TODO
     * */
    <T> void registerFeature(IFeature<T> feature);

    /**
     * TODO
     * */
    <T> void unregisterFeature(IFeature<T> feature);

    /**
     * TODO
     * */
    void unregisterFeature(String featureName);

    /**
     * TODO
     * */
    <T> IFeature<T> getFeatureByName(String featureName);

    /**
     * TODO
     * */
    boolean registered(String featureName);

    /**
     * TODO
     * */
    List<IFeature<?>> getFeatures();

    /**
     * TODO
     * */
    <T> void cancelConditionnaly(Object event, IFeature<T> feature, String message, FeaturePredicate<T> predicate);

    /**
     * TODO
     * */
    <T> void cancelConditionnaly(Object event, IFeature<T> feature, FeaturePredicate<T> predicate);

    /**
     * TODO
     * */
    <T> void cancelConditionnaly(Object event, String feature, String message, FeaturePredicate<T> predicate);

    /**
     * TODO
     * */
    <T> void cancelConditionnaly(Object event, String feature, FeaturePredicate<T> predicate);

    /**
     * TODO
     * */
    <T> void cancelEvent(Object event, String feature, String message);

    /**
     * TODO
     * */
    <T> void cancelEvent(Object event, IFeature<T> feature, String message);

    /**
     * TODO
     * */
    <T> IFeature<T> searchFeature(String featureName, Object defaultValue, Class<?> type, boolean global);

}
