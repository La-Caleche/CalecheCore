package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class SetIdParser extends AbstractParser {

    @Override
    public <T> T apply(ResultSet rs, T t, Query<T> query, Object parent) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getIdField(query.getClazz());
        Id idAnnotation = idField.getAnnotation(Id.class);

        if (idAnnotation == null)
            throw new RuntimeException("Class %s is not annotated with @Id".formatted(query.getClazz().getName()));

        String columnName = idAnnotation.column();
        if (columnName.isBlank() || columnName.equals("."))
            columnName = idField.getName();

        if (idAnnotation.type() == Id.Type.UUID)
            this.setValue(reflect, idField.getName(), rs.getObject(columnName, UUID.class));
        else if (idAnnotation.type() == Id.Type.AUTO_INCREMENT)
            this.setValue(reflect, idField.getName(), rs.getInt(columnName));
        else this.setValue(reflect, idField.getName(), rs.getString(columnName));

        reflect.call("cache");
        return t;
    }

}
