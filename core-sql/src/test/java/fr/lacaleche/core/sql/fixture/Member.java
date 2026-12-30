package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.BelongsTo;
import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

@Entity("members")
public class Member extends TracedModel {

    @Property
    private String uuid;

    @BelongsTo(column = "rank_id")
    private AbstractRank rank;

    public AbstractRank getRank() {
        return this.rank;
    }
}
