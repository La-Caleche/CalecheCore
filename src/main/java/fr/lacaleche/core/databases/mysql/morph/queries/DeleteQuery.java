package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.DeleteQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IUpdateQuery;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DeleteQuery<T> extends QueryImpl<T> implements IUpdateQuery<T> {

    private final SqlParser<T> parser;
    private final T object;
    private final DeleteQueryBuilder<T> builder;

    public DeleteQuery(Datastore datastore, T object) {
        super(datastore, (Class<T>) object.getClass());
        this.parser = new SqlParser<>(this);
        this.object = object;
        this.builder = new DeleteQueryBuilder<T>(this);

        this.buildQuery();
        this.execute();

        Reflect.on(this.object).call("deleted");
    }

    private void buildQuery() {
        ISqlModel sqlModel = (ISqlModel) this.object;

        this.getBuilder().delete(this.getParser().getTable());
        this.getBuilder().where(new Where("id", sqlModel.getId()));
    }

    private SqlParser<T> getParser() {
        return this.parser;
    }

    @Override
    public DeleteQueryBuilder<T> getBuilder() {
        return builder;
    }

    @Override
    public void close() {
    }

    @Override
    public void execute() {
        try {
            PreparedStatement preparedStatement = this.getBuilder().prepare();
            ResultSet set = this.getBuilder().execute();

            if (set != null) set.close();
            preparedStatement.close();
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }
}
