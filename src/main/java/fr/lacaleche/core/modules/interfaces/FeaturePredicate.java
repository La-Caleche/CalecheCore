package fr.lacaleche.core.modules.interfaces;

import fr.lacaleche.core.modules.features.interfaces.IFeature;

public interface FeaturePredicate<T> {

    boolean test(IFeature<T> feature, T value);

}
