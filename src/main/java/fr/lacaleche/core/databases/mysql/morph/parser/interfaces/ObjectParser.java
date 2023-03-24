package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;

import java.lang.reflect.InvocationTargetException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface ObjectParser<T> extends Parser<T> {

    void apply(ResultSet rs) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    T get();

    <U extends Parser<T>> U getParser(Class<? extends AbstractParser> clazz);

    List<? extends AbstractParser> getOrderedParsers();

}
