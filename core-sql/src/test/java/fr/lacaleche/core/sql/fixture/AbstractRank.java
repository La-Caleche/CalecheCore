package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.HasMany;
import fr.lacaleche.core.sql.model.annotation.Property;

import java.util.List;

/** What a platform replaces with its own class. */
@Entity("ranks")
public abstract class AbstractRank extends TracedModel {

    @Property
    private String slug;

    @HasMany(clazz = Permission.class, table = "rank_permissions", field = "rank_id", targetField = "permission_id")
    private List<Permission> permissions;

    public String getSlug() {
        return this.slug;
    }

    public List<Permission> getPermissions() {
        return this.permissions;
    }
}
