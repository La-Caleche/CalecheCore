package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.Property;
import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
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
import java.util.Locale;

public class PropertiesParser<T> extends AbstractParser<T> {

    public PropertiesParser(Query<T> query, Object parent) {
        super(query, parent);
    }

    @Override
    public void apply(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);

        for (Field f : this.getProperties()) {
            Property property = f.getAnnotation(Property.class);
            String columnName = property.column();
            if (columnName.isBlank() || columnName.equals("."))
                columnName = f.getName();

            this.setValue(reflect, f.getName(), rs.getObject(this.toSnakeCase(columnName)));
        }
    }

    @Override
    public void updateQuery(Reflect reflect, UpdateQueryBuilder<T> builder) {
        for (Field f : this.getProperties()) {
            Property property = f.getAnnotation(Property.class);
            String column = property.column().isBlank() || property.column().equalsIgnoreCase(".") ? f.getName() : property.column();

            builder.set(new Update(this.toSnakeCase(column), reflect.get(f.getName())));
        }
    }

    @Override
    public void insertQuery(Reflect reflect, InsertQueryBuilder<T> builder) {
        for (Field f : this.getProperties()) {
            Property property = f.getAnnotation(Property.class);
            String column = property.column().isBlank() || property.column().equalsIgnoreCase(".") ? f.getName() : property.column();

            builder.insert(new Insert(this.toSnakeCase(column), reflect.get(f.getName())));
        }
    }

    public List<Field> getProperties() {
        return this.getAnnotatedFields(Property.class);
    }

}
