package fr.lacaleche.core.sql;

import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.model.annotation.Entity;

/** A model that has its id without a row. */
@Entity("numbered")
class Numbered extends SqlModel {

    private final int number;

    Numbered(int number) {
        this.number = number;
    }

    @Override
    public int getId() {
        return this.number;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Numbered numbered && this.number == numbered.number;
    }

    @Override
    public int hashCode() {
        return this.number;
    }
}
