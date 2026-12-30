package fr.lacaleche.core.sql.model;

/** What this server just wrote in the database. The rows of the table {@code logs} are told too. */
public record ModelChange(Kind kind, SqlModel model) {

    public enum Kind {
        SAVED,
        INSERTED,
        DELETED
    }

    @Override
    public String toString() {
        return this.kind + " " + this.model.getClass().getSimpleName() + " #" + this.model.getId();
    }
}
