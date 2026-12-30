package fr.lacaleche.core.sql.fixture;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

/** Written once: neither changed, nor deleted, nor told in the logs. */
@Entity(value = "receipts", updateLocked = true, deleteLocked = true, logLocked = true)
public class Receipt extends TracedModel {

    @Property
    private String label;

    public Receipt(String label) {
        this.label = label;
    }

    public void setLabel(String label) {
        this.label = label;
        this.save();
    }
}
