package fr.lacaleche.core.databases.mysql.morph.queries;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.morph.parser.SqlParser;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.interfaces.ICountQuery;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CountQuery<T> extends QueryImpl<T> implements ICountQuery<T> {

    private final SqlParser<T> parser;
    private final SqlPredicate<T> predicate;
    private final SelectQueryBuilder<T> builder;
    private int count;

    public CountQuery(Class<T> clazz, Datastore datastore) {
        this(clazz, datastore, null);
    }

    public CountQuery(Class<T> clazz, Datastore datastore, SqlPredicate<T> sqlPredicate) {
        super(datastore, clazz);
        this.parser = new SqlParser<>(this);
        this.predicate = sqlPredicate;
        this.builder = new SelectQueryBuilder<>(this);
        this.count = 0;

        this.buildQuery();
        this.execute();
    }

    private void buildQuery() {
        this.getBuilder().select("COUNT(*)").from(this.getParser().getTable());
        if (this.predicate != null) this.getPredicate().resolve(this.getBuilder());
    }

    public SqlPredicate<T> getPredicate() {
        return predicate;
    }

    @Override
    public SelectQueryBuilder<T> getBuilder() {
        return builder;
    }

    private SqlParser<T> getParser() {
        return this.parser;
    }

    @Override
    public int count() {
        return this.count;
    }

    @Override
    public void close() {
    }

    @Override
    public void execute() {
        try {
            PreparedStatement statement = this.getBuilder().prepare();
            ResultSet set = this.getBuilder().execute();

            if (set.next()) this.count = set.getInt(1);

            set.close();
            statement.close();
        } catch (SQLException e) {
            SentryAPIImpl.getInstance().captureException(e);
        }
    }
}
