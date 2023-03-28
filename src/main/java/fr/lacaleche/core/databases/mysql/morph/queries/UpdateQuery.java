package fr.lacaleche.core.databases.mysql.morph.queries;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Update;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.IUpdateQuery;
import fr.lacaleche.core.databases.mysql.morph.parser.parsers.BelongsToParser;
import fr.lacaleche.core.databases.mysql.morph.parser.parsers.PropertiesParser;
import fr.lacaleche.core.logs.ILogs;
import fr.lacaleche.core.logs.LogsImpl;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.joor.Reflect;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class UpdateQuery<T> extends QueryImpl<T> implements IUpdateQuery<T> {

    private final SqlParser<T> parser;
    private final T object;
    private final UpdateQueryBuilder<T> builder;

    public UpdateQuery(Datastore datastore, T object) {
        super(datastore, (Class<T>) object.getClass());
        this.parser = new SqlParser<>(this);
        this.object = object;
        this.builder = new UpdateQueryBuilder<>(this);

        this.buildQuery();
        this.execute();

        Reflect.on(this.object).call("saved");
    }

    private void buildQuery() {
        ISqlModel sqlModel = (ISqlModel) this.object;
        Reflect reflect = Reflect.on(this.object);

        this.getBuilder().update(this.getParser().getTable());
        this.getParser().updateQuery(reflect, this.getBuilder());

        this.getBuilder().set(new Update("updated_at", new Timestamp(System.currentTimeMillis())));

        this.getBuilder().where(new Where("id", sqlModel.getId()));
    }

    private SqlParser<T> getParser() {
        return this.parser;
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
