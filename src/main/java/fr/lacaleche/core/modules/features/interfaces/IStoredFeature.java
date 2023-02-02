package fr.lacaleche.core.modules.features.interfaces;

import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;

@Entity("features")
public interface IStoredFeature<T> extends ISqlModel, IFeature<T> {



}
