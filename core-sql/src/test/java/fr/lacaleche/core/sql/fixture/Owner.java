package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.HasMany;
import fr.lacaleche.core.sql.model.annotation.Property;

import java.util.List;

public class Owner extends TracedModel implements Account {

    @Property
    private final String name;

    @HasMany(clazz = Warp.class, field = "owner_id")
    private List<Warp> warps;

    public Owner(String name) {
        this.name = name;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public List<Warp> getWarps() {
        return this.warps;
    }
}
