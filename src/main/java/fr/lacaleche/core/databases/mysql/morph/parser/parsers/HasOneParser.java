package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.HasOne;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class HasOneParser extends AbstractParser {

    @Override
    public <T> T apply(ResultSet rs, T t, Query<T> query, Object parent) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getIdField(query.getClazz());
        int tId = reflect.get(idField.getName());

        for (Field f : this.getHasOne(query.getClazz())) {
            HasOne hasOne = f.getAnnotation(HasOne.class);

            if (hasOne.table().isEmpty()) {
                SqlModel ref = new ModelFilter<SqlModel>().model(hasOne.clazz()).parent(t).sql((sql) -> sql.where(new Where(hasOne.field(), tId))).getOne();

                this.setValue(reflect, f.getName(), ref);
                continue;
            }

            Field hasOneIdField = this.getIdField(hasOne.clazz());
            Id idAnnotation = hasOneIdField.getAnnotation(Id.class);

            if (idAnnotation == null)
                continue;

            String idColumnName = idAnnotation.column();
            if (idColumnName.isBlank() || idColumnName.equals("."))
                idColumnName = hasOneIdField.getName();
            String finalIdColumnName = idColumnName;

            int id = this.getHasOneId(hasOne, tId);

            if (id == -1) continue;

            SqlModel ref = new ModelFilter<SqlModel>().model(hasOne.clazz()).parent(t).sql((sql) -> sql.where(new Where(finalIdColumnName, id))).getOne();

            this.setValue(reflect, f.getName(), ref);
        }

        return t;
    }

    private int getHasOneId(HasOne hasOne, int tId) throws SQLException {
        final Core core = Core.get();
        SimpleQuery<SqlModel> simpleQuery = new SimpleQuery<>(core.<SqlDatabase>getDatabase().getDatastore());
        SelectQueryBuilder<SqlModel> queryBuilder = new SelectQueryBuilder<>(simpleQuery);
        int id = -1;

        queryBuilder.select("*").from(hasOne.table()).where(new Where(hasOne.field(), tId));

        ResultSet set = queryBuilder.execute();
        if (set.next()) {
            id = set.getInt(hasOne.targetField());
        }
        queryBuilder.close();

        return id;
    }

    public List<Field> getHasOne(Class<?> clazz) {
        return this.getAnnotatedFields(clazz, HasOne.class);
    }

}
