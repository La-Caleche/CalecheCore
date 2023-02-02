package fr.lacaleche.core.modules.features.interfaces;

import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;

@Entity("feature_values")
public interface IStoredFeatureValue<T> extends ISqlModel, IFeatureValue<T> {
}
