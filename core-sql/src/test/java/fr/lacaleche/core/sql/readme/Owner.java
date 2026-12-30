package fr.lacaleche.core.sql.readme;

import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.HasMany;
import fr.lacaleche.core.sql.model.annotation.Property;

import java.util.List;

@Entity("owners")
public class Owner extends SqlModel {

    @Property
    private String name;

    @HasMany(clazz = Warp.class, field = "owner_id")
    private List<Warp> warps;

    public Owner(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public List<Warp> getWarps() {
        return this.warps;
    }
}
