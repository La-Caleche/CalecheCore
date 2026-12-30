package fr.lacaleche.core.sql.readme;

import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.BelongsTo;
import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

import java.time.LocalDateTime;

@Entity("warps")
public class Warp extends SqlModel {

    @Property
    private String name;

    @Property
    private LocalDateTime openedAt;

    @BelongsTo(column = "owner_id")
    private Owner owner;

    public Warp(String name, Owner owner) {
        this.name = name;
        this.owner = owner;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
        this.save();
    }
}
