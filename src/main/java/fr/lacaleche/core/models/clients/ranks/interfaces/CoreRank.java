package fr.lacaleche.core.models.clients.ranks.interfaces;

import fr.lacaleche.core.models.clients.ranks.PermissionImpl;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.models.i18n.interfaces.Locale;

import java.util.List;

@Entity("ranks")
public interface CoreRank extends ISqlModel {

    String getSlug();

    String getFormattedColor();

    boolean isDefault();

    List<PermissionImpl> getPermissions();

    int getPermissionLevel();

    String translatedName(Locale locale);

    boolean isStaff();

    boolean isAdmin();

}
