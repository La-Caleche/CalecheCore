package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.annotations.Reference;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.ObjectMapper;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Insert;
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

public class UpdateQuery<T> extends QueryImpl<T> implements IUpdateQuery<T> {

    private ObjectMapper<T> mapper;
    private T object;
    private UpdateQueryBuilder<T> builder;

    public UpdateQuery(Datastore datastore, T object) {
        super(datastore, (Class<T>) object.getClass());
        this.mapper = new ObjectMapper<T>(this);
        this.object = object;
        this.builder = new UpdateQueryBuilder<T>(this);

        this.buildQuery();
        this.execute();
    }

    private void buildQuery() {
        ISqlModel sqlModel = (ISqlModel) this.object;
        Reflect reflect = Reflect.on(this.object);

        this.getBuilder().update(this.getMapper().getTable());
        this.getMapper().getProperties().forEach(p -> {
            Property property = p.getAnnotation(Property.class);
            String column = property.column().isBlank() || property.column().equalsIgnoreCase(".") ? p.getName() : property.column();

            this.getBuilder().set(new Update(column.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT), reflect.get(p.getName())));
        });

        this.getMapper().getReferences().forEach(ref -> {
            Reference reference = ref.getAnnotation(Reference.class);
            String column = reference.column().isBlank() || reference.column().equalsIgnoreCase(".") ? ref.getName() : reference.column();

            this.getBuilder().set(new Update(column.replaceAll("([A-Z][a-z])", "_$1").toLowerCase(Locale.ROOT), this.getMapper().getReferenceId(reflect.get(ref.getName()))));
        });

        this.getBuilder().where(new Where("id", sqlModel.getId()));
    }

    private ObjectMapper<T> getMapper() {
        return this.mapper;
    }

    @Override
    public UpdateQueryBuilder<T> getBuilder() {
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
