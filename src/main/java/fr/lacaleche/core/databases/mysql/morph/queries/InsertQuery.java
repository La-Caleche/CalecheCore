package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.morph.ObjectMapper;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Insert;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IInsertQuery;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;

public class InsertQuery<T> extends QueryImpl<T> implements IInsertQuery<T> {

    private ObjectMapper<T> mapper;
    private T object;
    private InsertQueryBuilder<T> builder;

    public InsertQuery(Datastore datastore, T object) {
        super(datastore, (Class<T>) object.getClass());
        this.mapper = new ObjectMapper<T>(this);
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

        this.getBuilder().into(this.getMapper().getTable());
        this.getMapper().getProperties().forEach(p -> {
            Property property = p.getAnnotation(Property.class);
            String column = property.column().isBlank() || property.column().equalsIgnoreCase(".") ? p.getName() : property.column();

            this.getBuilder().insert(new Insert(column.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT), reflect.get(p.getName())));
        });

        this.getMapper().getBelongs().forEach(ref -> {
            BelongsTo belongs = ref.getAnnotation(BelongsTo.class);
            String column = belongs.column().isBlank() || belongs.column().equalsIgnoreCase(".") ? ref.getName() : belongs.column();

            this.getBuilder().insert(new Insert(column.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT), this.getMapper().getReferenceId(reflect.get(ref.getName()))));
        });
    }

    private ObjectMapper<T> getMapper() {
        return this.mapper;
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
                reflect.set(this.getMapper().getId().getName(), resultSet.getInt(1));
            }

            if (resultSet != null) resultSet.close();
            preparedStatement.close();
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }
}
