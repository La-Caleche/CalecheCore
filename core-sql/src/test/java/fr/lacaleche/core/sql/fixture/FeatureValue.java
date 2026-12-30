package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.BelongsTo;
import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

@Entity("feature_values")
public class FeatureValue extends TracedModel {

    @Property(column = "feature_value")
    private Object value;

    @BelongsTo(column = "feature_id")
    private Feature feature;

    public Object getValue() {
        return this.value;
    }

    public Feature getFeature() {
        return this.feature;
    }
}
