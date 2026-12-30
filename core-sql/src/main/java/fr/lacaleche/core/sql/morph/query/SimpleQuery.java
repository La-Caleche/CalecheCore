package fr.lacaleche.core.sql.morph.query;

/** A query about no class: for a builder used by hand. */
public final class SimpleQuery<T> extends Query<T> {

    public SimpleQuery(Datastore datastore) {
        super(datastore, null);
    }
}
