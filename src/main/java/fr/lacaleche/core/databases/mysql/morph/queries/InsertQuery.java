package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Insert;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IInsertQuery;
import fr.lacaleche.core.databases.mysql.morph.parser.parsers.BelongsToParser;
import fr.lacaleche.core.databases.mysql.morph.parser.parsers.PropertiesParser;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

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
        this.execute();
    }

    @Override
    public InsertQueryBuilder<T> getBuilder() {
        return builder;
    }

    private void buildQuery() {
        Reflect reflect = Reflect.on(this.object);

        this.getBuilder().into(this.getParser().getTable());
        this.getParser().<PropertiesParser<T>>getParser(PropertiesParser.class).insertQuery(reflect, this.getBuilder());
        this.getParser().<BelongsToParser<T>>getParser(BelongsToParser.class).insertQuery(reflect, this.getBuilder());
    }

    private SqlParser<T> getParser() {
        return this.parser;
    }

    @Override
    public void close() {
    }

    @Override
    public void execute() {
        try {
            PreparedStatement preparedStatement = this.getBuilder().prepare();
            ResultSet resultSet = this.getBuilder().execute();

            if (resultSet.next()) {
                Reflect reflect = Reflect.on(this.object);
                reflect.set(this.getParser().getIdField().getName(), resultSet.getInt(1));
            }

            resultSet.close();
            preparedStatement.close();
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }
}
