package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.ObjectMapper;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.DeleteQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Update;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IUpdateQuery;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class DeleteQuery<T> extends QueryImpl<T> implements IUpdateQuery<T> {

    private ObjectMapper<T> mapper;
    private T object;
    private DeleteQueryBuilder<T> builder;

    public DeleteQuery(Datastore datastore, T object) {
        super(datastore, (Class<T>) object.getClass());
        this.mapper = new ObjectMapper<T>(this);
        this.object = object;
        this.builder = new DeleteQueryBuilder<T>(this);

        this.buildQuery();
        this.execute();
    }

    private void buildQuery() {
        ISqlModel sqlModel = (ISqlModel) this.object;
        Reflect reflect = Reflect.on(this.object);

        this.getBuilder().delete(this.getMapper().getTable());
        this.getBuilder().where(new Where("id", sqlModel.getId()));
    }

    private ObjectMapper<T> getMapper() {
        return this.mapper;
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
