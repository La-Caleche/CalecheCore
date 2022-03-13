package fr.lacaleche.core.databases.mysql.morph.builder.queries;

import fr.lacaleche.core.databases.mysql.morph.ObjectMapper;
import fr.lacaleche.core.databases.mysql.morph.builder.QueryImpl;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;

import java.util.stream.Stream;

public class SelectQuery<T> extends QueryImpl<T> {

    private ObjectMapper<T> mapper;

    public SelectQuery(Datastore datastore, Class<T> clazz) {
        super(datastore, clazz);
        this.mapper = new ObjectMapper<T>(this);

        this.buildQuery();
    }

    private void buildQuery() {
        this.getBuilder().select("*").from(this.getMapper().getTable());
    }

    private ObjectMapper<T> getMapper() {
        return this.mapper;
    }

    @Override
    public Stream<T> stream() {
        return null;
    }
}
