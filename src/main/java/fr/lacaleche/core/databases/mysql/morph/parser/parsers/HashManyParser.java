package fr.lacaleche.core.databases.mysql.morph.parser.parsers;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.annotations.BelongsTo;
import fr.lacaleche.core.databases.mysql.models.annotations.HasMany;
import fr.lacaleche.core.databases.mysql.models.annotations.Id;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.Where;
import fr.lacaleche.core.databases.mysql.morph.builder.sql.WhereIn;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.queries.SimpleQuery;
import fr.lacaleche.core.utils.Logger;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public class HashManyParser<T> extends AbstractParser<T> {

    public HashManyParser(Query<T> query, Object parent) {
        super(query, parent);
    }

    @Override
    public void apply(ResultSet rs, T t) throws SQLException {
        Reflect reflect = Reflect.on(t);
        Field idField = this.getIdField();
        int tId = reflect.get(idField.getName());

        for (Field f : this.getHasMany()) {
            HasMany hasMany = f.getAnnotation(HasMany.class);
            Class<?> clazz = f.getType();

            if (!(clazz.isAssignableFrom(List.class) || clazz.isAssignableFrom(Set.class) || clazz.isAssignableFrom(Stream.class) || clazz.isAssignableFrom(Collection.class))) {
                Logger.warn("%s is not supported yet. Please use List, Set, Stream or Collection", clazz.getName());
                continue;
            }

            if (hasMany.table().isEmpty()) {
                Stream<SqlModel> models = new ModelFilter<SqlModel>().list((Class<SqlModel>) hasMany.clazz(), null, (queryBuilder) -> queryBuilder.where(new Where(hasMany.field(), tId)), t);
                List<SqlModel> refs = models.toList();

                this.setValue(reflect, f.getName(), refs);
                continue;
            }

            Field hasManyIdField = this.getIdField(hasMany.clazz());
            Id idAnnotation = hasManyIdField.getAnnotation(Id.class);

            if (idAnnotation == null)
                continue;

            String idColumnName = idAnnotation.column();
            if (idColumnName.isBlank() || idColumnName.equals("."))
                idColumnName = hasManyIdField.getName();
            String finalIdColumnName = idColumnName;

            List<Integer> ids = this.getHasManyIds(hasMany, tId);

            if (ids.isEmpty()) {
                this.setValue(reflect, f.getName(), new ArrayList<>());
                continue;
            }

            this.checkBelongs(hasMany, ids);

            Stream<SqlModel> models = new ModelFilter<SqlModel>().list((Class<SqlModel>) hasMany.clazz(), null, (queryBuilder) -> queryBuilder.whereIn(new WhereIn(finalIdColumnName, ids)), t);
            List<SqlModel> refs = models.toList();

            this.setValue(reflect, f.getName(), refs);
        }
    }

    private void checkBelongs(HasMany hasMany, List<Integer> ids) {
        Class<SqlModel> hasManyClazz = (Class<SqlModel>) hasMany.clazz();
        if (!this.getAnnotatedFields(hasManyClazz, BelongsTo.class).isEmpty()) {
            Logger.info("BelongsTo not empty for " + hasManyClazz.getName());
            for (Field bField : this.getAnnotatedFields(hasManyClazz, BelongsTo.class)) {
                BelongsTo belongsTo = bField.getAnnotation(BelongsTo.class);
                new ModelFilter<SqlModel>().list((Class<SqlModel>) bField.getType(), null, (queryBuilder) -> queryBuilder.whereIn(new WhereIn(belongsTo.column(), ids)));
            }
        }
    }

    private List<Integer> getHasManyIds(HasMany hasMany, int tId) throws SQLException {
        Core core = Core.get();
        SimpleQuery<SqlModel> simpleQuery = new SimpleQuery<>(core.<SqlDatabase>getDatabase().getDatastore());
        SelectQueryBuilder<SqlModel> queryBuilder = new SelectQueryBuilder<>(simpleQuery);
        List<Integer> ids = new ArrayList<>();

        queryBuilder.select("*").from(hasMany.table()).where(new Where(hasMany.field(), tId));

        ResultSet set = queryBuilder.execute();
        while (set.next()) {
            ids.add(set.getInt(hasMany.targetField()));
        }
        queryBuilder.close();

        return ids;
    }

    public List<Field> getHasMany() {
        return this.getAnnotatedFields(HasMany.class);
    }


}
