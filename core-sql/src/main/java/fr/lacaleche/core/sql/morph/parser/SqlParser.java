package fr.lacaleche.core.sql.morph.parser;

import fr.lacaleche.core.sql.cache.ModelCache;
import fr.lacaleche.core.sql.model.SqlModel;
import fr.lacaleche.core.sql.morph.builder.InsertQueryBuilder;
import fr.lacaleche.core.sql.morph.builder.UpdateQueryBuilder;
import fr.lacaleche.core.sql.morph.query.Query;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

/** Runs every parser of a database, the lowest priority first. */
public final class SqlParser {

    private static final Logger LOGGER = LoggerFactory.getLogger(SqlParser.class);

    private final Objenesis objenesis = new ObjenesisStd();
    private volatile List<Prioritized> parsers = List.of();

    public synchronized void add(Parser parser, int priority) {
        List<Prioritized> added = new ArrayList<>(this.parsers);
        added.add(new Prioritized(parser, priority));
        added.sort(Comparator.comparingInt(Prioritized::priority));
        this.parsers = List.copyOf(added);
    }

    /** Makes a model without calling its constructor, nor the initial values of its fields. */
    public <T extends SqlModel> T instantiate(Class<T> model) {
        return this.objenesis.newInstance(model);
    }

    /**
     * Fills a model from the row the results are at, then calls its {@code loaded()}. When one of its relations cannot
     * be read, or when {@code loaded()} throws, the exception comes out. A column that cannot be read is only told in the
     * logs, and the model is given without it: it is then never written, see {@link SqlModel#setHalfRead}.
     *
     * <p>Either way, a model this read put in the cache leaves it: the next search would find it there, not whole,
     * instead of reading its row again.
     */
    public <T extends SqlModel> void apply(ResultSet rows, T model, Query<T> query) {
        model.attachTo(query.database());
        model.setHalfRead(true);
        Reflect.on(model).set("cachedValues", new HashMap<String, Object>());

        ModelCache cache = query.database().cache();
        boolean wasCached = cache.holds(model);
        try {
            boolean whole = this.runParsers(rows, model, query);
            model.followEmptyFields();
            // Before loaded(), which may save.
            if (whole) model.setHalfRead(false);
            model.loaded();
            if (!whole && !wasCached) cache.forget(model);
        } catch (RuntimeException | Error problem) {
            model.setHalfRead(true);
            if (!wasCached) cache.forget(model);
            throw problem;
        }
    }

    /** @return false if one of them failed */
    private <T extends SqlModel> boolean runParsers(ResultSet rows, T model, Query<T> query) {
        boolean whole = true;
        for (Prioritized prioritized : this.parsers) {
            Parser parser = prioritized.parser();
            try {
                parser.apply(rows, model, query);
            } catch (SQLException exception) {
                whole = false;
                LOGGER.warn("{} could not read its fields of the {} #{}, which keep the values they had. It cannot be saved",
                        parser.getClass().getSimpleName(), query.getClazz().getSimpleName(), model.getId(), exception);
            }
        }
        return whole;
    }

    public <T> void insertQuery(Reflect model, InsertQueryBuilder<T> builder) {
        for (Prioritized prioritized : this.parsers) prioritized.parser().insertQuery(model, builder);
    }

    public <T> void updateQuery(Reflect model, UpdateQueryBuilder<T> builder) {
        for (Prioritized prioritized : this.parsers) prioritized.parser().updateQuery(model, builder);
    }

    private record Prioritized(Parser parser, int priority) {
    }
}
