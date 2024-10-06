package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.InsertQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.UpdateQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Insert;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Update;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class PropertiesParser extends AbstractParser {

    @Override
    public <T> T apply(ResultSet rs, T t, Query<T> query, Object parent) throws SQLException {
        Reflect reflect = Reflect.on(t);

        for (Field f : this.getProperties(query.getClazz())) {
            Property property = f.getAnnotation(Property.class);
            String columnName = property.column();
            if (columnName.isBlank() || columnName.equals("."))
                columnName = f.getName();

            this.setValue(reflect, f.getName(), rs.getObject(this.toSnakeCase(columnName)));
        }

        return t;
    }

    @Override
    public <T> void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) {
        for (Field f : this.getProperties(builder.getQuery().getClazz())) {
            Property property = f.getAnnotation(Property.class);
            String column = property.column().isBlank() || property.column().equalsIgnoreCase(".") ? f.getName() : property.column();

            builder.set(new Update(this.toSnakeCase(column), reflect.get(f.getName())));
        }
    }

    @Override
    public <T> void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder) {
        for (Field f : this.getProperties(builder.getQuery().getClazz())) {
            Property property = f.getAnnotation(Property.class);
            String column = property.column().isBlank() || property.column().equalsIgnoreCase(".") ? f.getName() : property.column();

            builder.insert(new Insert(this.toSnakeCase(column), reflect.get(f.getName())));
        }
    }

    public List<Field> getProperties(Class<?> clazz) {
        return this.getAnnotatedFields(clazz, Property.class);
    }

}
