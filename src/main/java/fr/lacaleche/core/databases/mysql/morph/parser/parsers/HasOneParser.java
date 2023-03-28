package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.HasOne;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.WhereIn;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.stream.Stream;

public class HasOneParser<T> extends AbstractParser<T> {

    public HasOneParser(Query<T> query, Object parent) {
        super(query, parent);
    }

    @Override
    public void apply(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getIdField();
        int tId = reflect.get(idField.getName());

        for (Field f : this.getHasOne()) {
            HasOne hasOne = f.getAnnotation(HasOne.class);
            Class<?> clazz = f.getType();

            if (hasOne.table().isEmpty()) {
                Stream<SqlModel> models = new ModelFilter<SqlModel>().list((Class<SqlModel>) hasOne.clazz(), null, (queryBuilder) -> queryBuilder.where(new Where(hasOne.field(), tId)), t);
                SqlModel ref = models.findFirst().orElse(null);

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

            Stream<SqlModel> models = new ModelFilter<SqlModel>().list((Class<SqlModel>) hasOne.clazz(), null, (queryBuilder) -> queryBuilder.whereIn(new WhereIn(finalIdColumnName, id)), t);
            SqlModel ref = models.findFirst().orElse(null);

            this.setValue(reflect, f.getName(), ref);
        }
    }

    private int getHasOneId(HasOne hasOne, int tId) throws SQLException {
        Core core = Core.get();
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

    public List<Field> getHasOne() {
        return this.getAnnotatedFields(HasOne.class);
    }

}
