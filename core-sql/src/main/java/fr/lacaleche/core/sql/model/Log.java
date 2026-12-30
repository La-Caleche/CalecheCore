package fr.lacaleche.core.sql.model;

import fr.lacaleche.core.sql.model.annotation.Entity;
import fr.lacaleche.core.sql.model.annotation.Property;

/** A row of the table {@code logs}: written each time a model is inserted, saved or deleted. */
@Entity(value = "logs", logLocked = true, updateLocked = true, deleteLocked = true)
public class Log extends SqlModel {

    @Property
    private String source;

    @Property
    private String data;

    /**
     * @param source what was done, and to which class: {@code Update Warp}
     * @param data   the id, and for an update each field before and after, in JSON
     */
    public Log(String source, String data) {
        this.source = source;
        this.data = data;
    }

    public String getSource() {
        return this.source;
    }

    public String getData() {
        return this.data;
    }
}
