package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.annotations.Reference;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.ObjectMapper;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Insert;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Update;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IInsertQuery;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Locale;
import java.util.stream.Stream;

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

        this.getMapper().getReferences().forEach(ref -> {
            Reference reference = ref.getAnnotation(Reference.class);
            String column = reference.column().isBlank() || reference.column().equalsIgnoreCase(".") ? ref.getName() : reference.column();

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
