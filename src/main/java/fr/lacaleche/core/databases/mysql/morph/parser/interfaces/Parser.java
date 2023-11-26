package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.annotations.Entity;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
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

public interface Parser<T> {

    void apply(ResultSet rs, T t) throws SQLException, InvocationTargetException, NoSuchMethodException, IllegalAccessException;

    void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) throws SQLException;

    void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder);

    int getReferenceId(Object object);

    Class<T> getClazz();

    Query<T> getQuery();

    Object getParent();

    List<Field> getAnnotatedFields(Class<? extends Annotation> annotation);

    List<Field> getAnnotatedFields(Class<?> clazz, Class<? extends Annotation> annotation);

    Field getIdField();

    Field getIdField(Class<?> clazz);

    String getTable();

    String getTable(Class<?> clazz);

    void setValue(Reflect reflect, String name, Object value);

    SqlDatabase getDatabase();

}
