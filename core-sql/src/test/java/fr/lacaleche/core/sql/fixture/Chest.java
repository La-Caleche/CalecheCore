package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

@Entity("chests")
public class Chest extends TracedModel {

    @Property
    private String name;

    @TextBlob
    private String content;

    public Chest(String name, String content) {
        this.name = name;
        this.content = content;
    }

    public void setContent(String content) {
        this.name = this.name + "'";
        this.content = content;
        this.save();
    }
}
