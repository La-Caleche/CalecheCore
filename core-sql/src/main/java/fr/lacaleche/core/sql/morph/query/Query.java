package fr.lacaleche.core.sql.morph.query;

import fr.lacaleche.core.sql.Database;

import java.sql.Connection;

/** What a builder needs to know of the query it writes: the database it goes to, and the class it is about. */
public abstract class Query<T> {

    private final Datastore datastore;
    private final Class<T> clazz;

    protected Query(Datastore datastore, Class<T> clazz) {
        this.datastore = datastore;
        this.clazz = clazz;
    }

    /** @return null for a query about no class */
    public Class<T> getClazz() {
        return this.clazz;
    }

    public Connection getConnection() {
        return this.database().connection();
    }

    public Database database() {
        return this.datastore.database();
    }
}
