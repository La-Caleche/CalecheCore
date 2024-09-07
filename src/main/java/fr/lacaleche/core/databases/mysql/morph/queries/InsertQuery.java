package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IInsertQuery;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.seripet.None;
import io.vavr.control.Either;
import io.vavr.control.Try;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InsertQuery<T> extends QueryImpl<T> implements IInsertQuery<T> {

    private final SqlParser<T> parser;
    private final T object;
    private final InsertQueryBuilder<T> builder;

    public InsertQuery(Datastore datastore, T object) {
        super(datastore, (Class<T>) object.getClass());
        this.parser = new SqlParser<>(this);
        this.object = object;
        this.builder = new InsertQueryBuilder<>(this);

        this.buildQuery();
        Try.run(this::execute).onFailure(e -> {
            throw new RuntimeException(e);
        }).onSuccess(t -> Reflect.on(this.object).call("inserted"));
    }

    @Override
    public InsertQueryBuilder<T> getBuilder() {
        return builder;
    }

    private void buildQuery() {
        Reflect reflect = Reflect.on(this.object);

        this.getBuilder().into(this.getParser().getTable());
        this.getParser().insertQuery(reflect, this.getBuilder());
    }

    private SqlParser<T> getParser() {
        return this.parser;
    }

    @Override
    public void close() {
    }

    @Override
    public void execute() throws SQLException {
        try (
                final PreparedStatement preparedStatement = this.getBuilder().prepare();
                final ResultSet resultSet = this.getBuilder().execute();
        ) {
            if (resultSet.next()) {
                Reflect reflect = Reflect.on(this.object);
                reflect.set(this.getParser().getIdField().getName(), resultSet.getInt(1));
            }
        }
    }
}
