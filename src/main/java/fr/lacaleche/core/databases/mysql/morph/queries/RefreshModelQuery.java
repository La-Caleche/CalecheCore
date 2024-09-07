package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.ISelectQuery;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import io.vavr.control.Try;
import org.joor.Reflect;

import java.lang.reflect.InvocationTargetException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class RefreshModelQuery<T> extends QueryImpl<T> implements ISelectQuery<T> {

    private final SqlParser<T> parser;
    private Set<T> set;
    private Stream<T> stream;
    private final SqlPredicate<T> predicate;
    private final SelectQueryBuilder<T> builder;

    private final T t;

    public RefreshModelQuery(T t, Datastore datastore) {
        this(t, datastore, null);
    }

    public RefreshModelQuery(T t, Datastore datastore, Object parent) {
        this(t, datastore, parent, null);
    }

    public RefreshModelQuery(T t, Datastore datastore, Object parent, SqlPredicate<T> sqlPredicate) {
        super(datastore, (Class<T>) t.getClass());
        this.parser = new SqlParser<>(this, parent);
        this.set = new HashSet<>();
        this.predicate = sqlPredicate;
        this.builder = new SelectQueryBuilder<>(this);

        this.t = t;

        this.buildQuery();
        Try.run(this::execute).onFailure(e -> {
            throw new RuntimeException(e);
        });
    }

    private void buildQuery() {
        this.getBuilder().select("*").from(this.getParser().getTable());
        if (this.getPredicate() != null) {
            this.getPredicate().resolve(this.getBuilder());
        }
    }

    @Override
    public SelectQueryBuilder<T> getBuilder() {
        return builder;
    }

    @Override
    public SqlPredicate<T> getPredicate() {
        return predicate;
    }

    private SqlParser<T> getParser() {
        return this.parser;
    }

    @Override
    public Stream<T> stream() {
        if (this.stream == null) this.stream = this.set.stream();
        return this.stream;
    }

    @Override
    public void close() {
        this.set.clear();
        this.set = null;

        this.stream.close();
        this.stream = null;
    }

    @Override
    public void execute() throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        try (
                final PreparedStatement statement = this.getBuilder().prepare();
                final ResultSet set = this.getBuilder().execute();
        ) {
            while (set.next()) {
                this.getParser().apply(set, this.t);
                this.set.add(this.getParser().get());
            }
            this.set = this.set.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        }
    }
}
