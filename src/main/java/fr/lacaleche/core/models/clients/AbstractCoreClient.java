package fr.lacaleche.core.models.clients;

import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.models.annotations.HasMany;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.models.clients.ranks.AbstractCoreRank;
import fr.lacaleche.core.models.clients.ranks.PermissionImpl;
import fr.lacaleche.core.models.clients.ranks.interfaces.CoreRank;
import fr.lacaleche.core.models.clients.ranks.interfaces.Permission;
import fr.lacaleche.core.models.i18n.LocaleImpl;
import fr.lacaleche.core.models.i18n.builder.TranslationBuilder;
import fr.lacaleche.core.models.i18n.interfaces.Locale;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public abstract class AbstractCoreClient<L extends Locale<? extends TranslationBuilder<?>>, R extends CoreRank> extends SqlModel implements CoreClient<L, R> {

    @Property
    private final String uuid;
    @Property
    private String username;

    @BelongsTo(column = "rank_id")
    protected AbstractCoreRank rank;

    @BelongsTo(column = "locale_id")
    protected LocaleImpl locale;

    @HasMany(clazz = PermissionImpl.class, table = "client_permissions", field = "client_id", targetField = "permission_id")
    private List<PermissionImpl> permissions;

    public AbstractCoreClient(UUID uuid, String username) {
        super();

        this.uuid = uuid.toString();
        this.username = username;
        this.rank = new ModelFilter<AbstractCoreRank>().model(AbstractCoreRank.class).cache(AbstractCoreRank::isDefault).getOne();
        this.locale = new ModelFilter<LocaleImpl>().model(LocaleImpl.class).cache(LocaleImpl::isDefault).getOne();
        this.permissions = new ArrayList<>();

        this.insertOrSave();
    }

    @Override
    public void loaded() {
        this.startExpiration();
    }

    @Override
    public void startExpiration() {
        this.expireIn(30 * 1000);
    }

    @Override
    public UUID getUUID() {
        return UUID.fromString(this.uuid);
    }

    @Override
    public String getUsername() {
        return this.username;
    }

    @Override
    public void setUsername(String username) {
        this.username = username;
        this.save();
    }

    @Override
    public void setRank(CoreRank coreRank) {
        this.rank = (AbstractCoreRank) coreRank;
        this.save();
    }

    @Override
    public void setLocale(L locale) {
        this.locale = (LocaleImpl) locale;
        this.save();
    }

    @Override
    public boolean hasPermission(Permission permission) {
        Stream<PermissionImpl> permissions = Stream.concat(
                this.rank.getPermissions().stream(),
                this.permissions.stream()).distinct();
        return permissions.anyMatch(perm -> perm.getId() == permission.getId());
    }

    @Override
    public boolean hasPermission(String slug) {
        Permission permission = new ModelFilter<PermissionImpl>().model(PermissionImpl.class)
                .cache(perm -> perm.getSlug().equals(slug))
                .sql((sqlBuilder) -> sqlBuilder.where(new Where("slug", slug))).saveInCache()
                .def(() -> {
                    PermissionImpl newPermission = new PermissionImpl(slug);
                    newPermission.save();
                    return newPermission;
                })
                .getOne();
        return this.hasPermission(permission);
    }

    @Override
    public boolean hasPermissionOrLevel(String permission, int level) {
        if (this.rank.getPermissionLevel() >= level) {
            return true;
        }
        return this.hasPermission(permission);
    }

    @Override
    public boolean hasPermissionOrLevel(Permission permission, int level) {
        if (this.rank.getPermissionLevel() >= level) {
            return true;
        }
        return this.hasPermission(permission);
    }

    @Override
    public boolean isStaff() {
        return this.rank.isStaff();
    }

    @Override
    public boolean isAdmin() {
        return this.rank.isAdmin();
    }

    @Override
    public String toString() {
        return "ClientImpl { id='%d', uuid='%s', rank='%s', locale='%s' }".formatted(this.getId(), uuid, rank, locale);
    }

}
