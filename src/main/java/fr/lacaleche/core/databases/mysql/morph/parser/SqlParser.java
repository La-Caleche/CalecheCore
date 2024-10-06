package fr.lacaleche.core.databases.mysql.morph.parser;

import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.ObjectParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.Parser;
import fr.lacaleche.core.utils.commons.pairs.IPair;
import fr.lacaleche.core.utils.logger.Logger;
import org.joor.Reflect;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

public class SqlParser extends AbstractParser implements ObjectParser {

    private final Objenesis objenesis;
    private List<Parser> orderedParsers;

    public SqlParser(List<IPair<Integer, Parser>> parsers) {
        this.objenesis = new ObjenesisStd();
        this.reloadParserOrder(parsers);
    }

    @Override
    public <T> T apply(ResultSet rs, Query<T> query, Object parent) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        T result = this.objenesis.newInstance(query.getClazz());
        return this.apply(rs, result, query, parent);
    }

    @Override
    public <T> T apply(ResultSet rs, T result, Query<T> query, Object parent) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException {
        Reflect reflect = Reflect.on(result);
        Map<String, String> cachedvalues = new HashMap<>();
        reflect.set("cachedValues", cachedvalues);

        this.orderedParsers.forEach((parser) -> {
            try {
                parser.apply(rs, result, query, parent);
            } catch (SQLException | InvocationTargetException | NoSuchMethodException | IllegalAccessException e) {
                Logger.warning("Unable to apply parser %s", parser.getClass().getName());
                Logger.warning("└ Error : %s", e.getMessage());
            }
        });
        if (result == null) return null;
        this.loaded(result);
        return this.valid(result) ? result : null;
    }

    @Override
    public <T> void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder) {
        this.orderedParsers.forEach((parser) -> parser.insertQuery(reflect, builder));
    }

    @Override
    public <T> void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) {
        this.orderedParsers.forEach((parser) -> {
            try {
                parser.updateQuery(reflect, builder);
            } catch (SQLException e) {
                Logger.warning("Unable to apply update query parser %s", parser.getClass().getName());
                Logger.warning("└ Error : %s", e.getMessage());
            }
        });
    }

    @Override
    public List<Parser> getOrderedParsers() {
        return orderedParsers;
    }

    @Override
    public Parser getParser(Class<? extends Parser> clazz) {
        return this.orderedParsers.stream().filter((parser) -> parser.getClass().equals(clazz)).findFirst().orElse(null);
    }

    public void reloadParserOrder(List<IPair<Integer, Parser>> parsers) {
        List<IPair<Integer, Parser>> prioritizedParsers = new ArrayList<>(parsers);
        prioritizedParsers.sort(Comparator.comparingInt(IPair::getLeft));

        this.orderedParsers = prioritizedParsers.stream().map(IPair::getRight).toList();
    }

    private <T> void loaded(T t) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = t.getClass().getMethod("loaded");
        method.invoke(t);
    }

    private <T> boolean valid(T t) throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = t.getClass().getMethod("valid");
        return (boolean) method.invoke(t);
    }

}
