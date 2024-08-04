package fr.lacaleche.core.databases.mysql.morph.parser;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.ObjectParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.Parser;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class SqlParser<T> extends AbstractParser<T> implements ObjectParser<T> {

    private final Objenesis objenesis;
    private T result;
    private boolean valid = false;

    private List<? extends AbstractParser> orderedParsers;

    public SqlParser(Query<T> query, Object parent) {
        super(query, parent);

        this.objenesis = new ObjenesisStd();

        List<IPair<Integer, Class<? extends AbstractParser>>> prioritizedParsers = new ArrayList<>(getDatabase().getParsers());
        prioritizedParsers.sort(Comparator.comparingInt(IPair::getLeft));

        this.orderedParsers = prioritizedParsers.stream().map(IPair::getRight).map((clazz) -> {
            try {
                return clazz.getConstructor(Query.class, Object.class).newInstance(this.getQuery(), this.getParent());
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
                Logger.warn("Unable to instantiate parser %s", clazz.getName());
                return null;
            }
        }).toList();
    }

    public SqlParser(Query<T> query) {
        this(query, null);
    }

    @Override
    public void apply(ResultSet rs) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        this.result = this.objenesis.newInstance(this.getClazz());

        Reflect reflect = Reflect.on(this.result);
        Map<String, String> cachedvalues = new HashMap<>();
        reflect.set("cachedValues", cachedvalues);

        this.apply(rs, this.result);
    }

    @Override
    public void apply(ResultSet rs, T t) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        this.orderedParsers.forEach((parser) -> {
            try {
                parser.apply(rs, t);
            } catch (SQLException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
                Logger.warn("Unable to apply parser %s", parser.getClass().getName());
                Logger.warn("└ Error : %s", e.getMessage());
            }
        });

        this.loaded(t);
        this.valid = this.valid(t);
    }

    @Override
    public void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder) {
        this.orderedParsers.forEach((parser) -> parser.insertQuery(reflect, builder));
    }

    @Override
    public void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) {
        this.orderedParsers.forEach((parser) -> {
            try {
                parser.updateQuery(reflect, builder);
            } catch (SQLException e) {
                Logger.warn("Unable to apply update query parser %s", parser.getClass().getName());
                Logger.warn("└ Error : %s", e.getMessage());
            }
        });
    }

    @Override
    public List<? extends AbstractParser> getOrderedParsers() {
        return orderedParsers;
    }

    @Override
    public T get() {
        return this.valid ? this.result : null;
    }

    @Override
    public <U extends Parser<T>> U getParser(Class<? extends AbstractParser> clazz) {
        return (U) this.orderedParsers.stream().filter((parser) -> parser.getClass().equals(clazz)).findFirst().orElse(null);
    }

    private void loaded(T t) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = t.getClass().getMethod("loaded");
        method.invoke(t);
    }

    private boolean valid(T t) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = t.getClass().getMethod("valid");
        return (boolean) method.invoke(t);
    }

}
