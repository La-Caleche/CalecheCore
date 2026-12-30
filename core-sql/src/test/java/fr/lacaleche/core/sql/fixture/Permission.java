package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

@Entity("permissions")
public class Permission extends TracedModel {

    @Property
    private String slug;

    public String getSlug() {
        return this.slug;
    }
}
