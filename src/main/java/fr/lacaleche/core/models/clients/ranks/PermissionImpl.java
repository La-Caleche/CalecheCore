package fr.lacaleche.core.models.clients.ranks;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.models.clients.ranks.interfaces.Permission;

public class PermissionImpl extends SqlModel implements Permission {

    @Property
    private String slug;

    public PermissionImpl(String slug) {
        super();

        this.slug = slug;

        this.insertOrSave();
    }

    @Override
    public String getSlug() {
        return slug;
    }

}
