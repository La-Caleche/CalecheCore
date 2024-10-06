package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IInsertQuery;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import io.vavr.control.Try;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class InsertQuery<T> extends QueryImpl<T> implements IInsertQuery<T> {

    private final T object;
    private final InsertQueryBuilder<T> builder;

    public InsertQuery(Datastore datastore, T object) {
        super(datastore, object.getClass());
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

        this.getBuilder().into(this.getParser().getTable(this.getClazz()));
        this.getParser().insertQuery(reflect, this.getBuilder());
    }

    @Override
    public void close() {
    }

    @Override
    public void execute() throws SQLException {
        try (
                PreparedStatement preparedStatement = this.getBuilder().prepare();
                ResultSet resultSet = this.getBuilder().execute();
        ) {
            if (resultSet.next()) {
                Reflect reflect = Reflect.on(this.object);
                reflect.set(this.getParser().getIdField(this.getClazz()).getName(), resultSet.getInt(1));
            }
        }
    }
}
