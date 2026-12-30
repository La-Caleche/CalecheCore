package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.BelongsTo;
import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

import java.time.LocalDateTime;

@Entity("warps")
public class Warp extends TracedModel {

    @Property
    private String name;

    @Property
    private String host;

    @Property
    private int visits;

    @Property
    private boolean isPublic;

    @Property(column = "opened")
    private LocalDateTime openedAt;

    @BelongsTo(column = "owner_id")
    private Owner owner;

    public Warp(String name, String host) {
        this.name = name;
        this.host = host;
    }

    /** One warp is not to be used: Morph leaves it out of what it gives. */
    @Override
    public boolean valid() {
        return super.valid() && !"lost".equals(this.name);
    }

    @Override
    public boolean expire() {
        return super.expire() && !"kept".equals(this.name);
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
        this.save();
    }

    public String getHost() {
        return this.host;
    }

    public void setHost(String host) {
        this.host = host;
        this.save();
    }

    public int getVisits() {
        return this.visits;
    }

    public void setVisits(int visits) {
        this.visits = visits;
        this.save();
    }

    public boolean isPublic() {
        return this.isPublic;
    }

    public void setPublic(boolean isPublic) {
        this.isPublic = isPublic;
        this.save();
    }

    public LocalDateTime getOpenedAt() {
        return this.openedAt;
    }

    public void setOpenedAt(LocalDateTime openedAt) {
        this.openedAt = openedAt;
        this.save();
    }

    public Owner getOwner() {
        return this.owner;
    }

    public void setOwner(Owner owner) {
        this.owner = owner;
        this.save();
    }
}
