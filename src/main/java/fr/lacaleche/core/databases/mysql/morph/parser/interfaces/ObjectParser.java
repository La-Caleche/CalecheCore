package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;

import java.lang.reflect.InvocationTargetException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface ObjectParser extends Parser {

    <T> T apply(ResultSet rs, Query<T> query, Object parent) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    Parser getParser(Class<? extends Parser> clazz);

    List<Parser> getOrderedParsers();

}
