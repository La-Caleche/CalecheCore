package fr.lacaleche.core.models.clients.ranks;

import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.models.clients.ranks.interfaces.CoreRank;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.HasMany;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;

import java.util.List;

public abstract class AbstractCoreRank extends SqlModel implements CoreRank {

    @Property
    private String slug;

    @Property
    private String formattedColor;

    @Property
    private boolean isDefault;

    @HasMany(clazz = PermissionImpl.class, table = "rank_permissions", field = "rank_id", targetField = "permission_id")
    private List<PermissionImpl> permissions;

    @Property
    private int permLevel;

    @Override
    public String getSlug() {
        return slug;
    }

    @Override
    public String getFormattedColor() {
        return formattedColor;
    }

    @Override
    public boolean isDefault() {
        return isDefault;
    }

    @Override
    public List<PermissionImpl> getPermissions() {
        return permissions;
    }

    @Override
    public int getPermissionLevel() {
        return permLevel;
    }

    @Override
    public String translatedName(Locale locale) {
        return locale.t("global.ranks.%s".formatted(this.slug)).build();
    }

    @Override
    public boolean isStaff() {
        return this.getPermissionLevel() >= 20;
    }

    @Override
    public boolean isAdmin() {
        return this.getPermissionLevel() >= 100;
    }

    @Override
    public String toString() {
        return "RankImpl { slug='%s', formattedColorCode='%s', staff='%b' }".formatted(slug, formattedColor, isStaff());
    }
}
