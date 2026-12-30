package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.HasMany;
import fr.lacaleche.core.sql.model.annotation.HasOne;
import fr.lacaleche.core.sql.model.annotation.Property;

import java.util.List;

@Entity("teams")
public class Team extends TracedModel {

    @Property
    private String name;

    @HasMany(clazz = Warp.class, table = "team_warps", field = "team_id", targetField = "warp_id")
    private List<Warp> warps;

    @HasOne(clazz = Badge.class, table = "team_badges", field = "team_id", targetField = "badge_id")
    private Badge badge;

    public List<Warp> getWarps() {
        return this.warps;
    }

    public Badge getBadge() {
        return this.badge;
    }
}
