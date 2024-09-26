package fr.lacaleche.core.models.clients;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.WhereNot;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import fr.lacaleche.core.models.i18n.builder.TranslationBuilder;
import fr.lacaleche.core.models.i18n.interfaces.Locale;
import fr.lacaleche.core.models.i18n.interfaces.Translation;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.models.clients.ranks.interfaces.Permission;
import fr.lacaleche.core.models.clients.ranks.interfaces.CoreRank;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Stream;

@Entity("clients")
public interface CoreClient<L extends Locale<? extends TranslationBuilder<?>>, R extends CoreRank> extends ISqlModel {

    UUID getUUID();

    String getUsername();

    void setUsername(String username);

    void setLocale(L locale);

    L getLocale();

    void setRank(R coreRank);

    R getRank();

    boolean isStaff();

    boolean isAdmin();

    boolean hasPermission(Permission permission);

    boolean hasPermission(String permission);

    boolean hasPermissionOrLevel(String permission, int level);

    boolean hasPermissionOrLevel(Permission permission, int level);

    void startExpiration();

    static Stream<String> allClientUsernames() {
        Collection<String> usernames = new ArrayList<>();
        SimpleQuery<String> query = new SimpleQuery<>(Core.get().<SqlDatabase>getDatabase().getDatastore());
        try (SelectQueryBuilder<String> queryBuilder = new SelectQueryBuilder<>(query).select("username").from("clients").where(new WhereNot.NotNull("username"))) {
            ResultSet set = queryBuilder.execute();
            while (set.next())
                usernames.add(set.getString("username"));
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
        return usernames.stream();
    }

}
