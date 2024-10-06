package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import org.joor.Reflect;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface Parser {

    <T> T apply(ResultSet rs, T t, Query<T> query, Object parent) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    <T> void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) throws SQLException;

    <T> void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder);

    int getReferenceId(Object object);

    List<Field> getAnnotatedFields(Class<?> clazz, Class<? extends Annotation> annotation);

    Field getIdField(Class<?> clazz);

    String getTable(Class<?> clazz);

    void setValue(Reflect reflect, String name, Object value);

    SqlDatabase getDatabase();

}
