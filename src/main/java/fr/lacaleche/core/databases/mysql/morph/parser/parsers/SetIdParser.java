package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.utils.Logger;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SetIdParser<T> extends AbstractParser<T> {

    public SetIdParser(Query<T> query, Object parent) {
        super(query, parent);
    }

    @Override
    public void apply(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getIdField();
        Id idAnnotation = idField.getAnnotation(Id.class);

        if (idAnnotation == null)
            throw new RuntimeException("Class %s is not annotated with @Id".formatted(this.getClazz().getName()));

        String columnName = idAnnotation.column();
        if (columnName.isBlank() || columnName.equals("."))
            columnName = idField.getName();

        this.setValue(reflect, idField.getName(), rs.getInt(columnName));
    }

}
