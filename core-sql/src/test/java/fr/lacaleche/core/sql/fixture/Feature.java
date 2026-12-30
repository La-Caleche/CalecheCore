package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.HasOne;
import fr.lacaleche.core.sql.model.annotation.Property;

@Entity("features")
public class Feature extends TracedModel {

    @Property
    private String name;

    @HasOne(clazz = FeatureValue.class, field = "feature_id")
    private FeatureValue value;

    public FeatureValue getValue() {
        return this.value;
    }
}
