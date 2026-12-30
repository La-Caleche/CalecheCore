package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

@Entity("badges")
public class Badge extends TracedModel {

    @Property
    private String colour;

    public String getColour() {
        return this.colour;
    }
}
