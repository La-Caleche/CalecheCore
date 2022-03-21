package fr.lacaleche.core.databases.generic;

import com.mysql.cj.xdevapi.ClientImpl;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.generic.interfaces.IModelFilter;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.databases.mysql.morph.interfaces.ISelectQuery;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Query;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.promises.Default;

import javax.xml.crypto.Data;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

public class ModelFilter<T extends Model> implements IModelFilter<T> {

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate) {
        CalecheCore core = CalecheCore.get();
        Collection<T> findedModel = CalecheCore.get().getModelManager().get(clazz);
        T object = findedModel.stream().filter(predicate).findFirst().orElse(null);

        if (object == null) {
            if (core.getDatabase() instanceof SqlDatabase) {
                ISelectQuery<T> query = ((SqlDatabase) core.getDatabase()).getDatastore().find(clazz);
                object = query.stream().filter(predicate).findFirst().orElse(null);

                if (object != null && object instanceof Model) ((Model) object).insert();

                query.close();
            }
        }

        return object;
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def) {
        T object = find(clazz, predicate);

        if (object == null) {
            object = def.resolve();
        }

        return object;
    }

    @Override
    public T findWithSql(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate) {
        CalecheCore core = CalecheCore.get();
        Collection<T> findedModel = CalecheCore.get().getModelManager().get(clazz);
        T object = findedModel.stream().filter(predicate).findFirst().orElse(null);

        if (object == null) {
            if (core.getDatabase() instanceof SqlDatabase) {
                ISelectQuery<T> query = ((SqlDatabase) core.getDatabase()).getDatastore().find(clazz, sqlPredicate);
                object = query.stream().filter(predicate).findFirst().orElse(null);

                if (object != null && object instanceof Model) ((Model) object).insert();

                query.close();
            }
        }

        return object;
    }

    @Override
    public T findWithSqlOrDefault(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate, Default<T> def) {
        T object = findWithSql(clazz, predicate, sqlPredicate);

        if (object == null) {
            object = def.resolve();
        }

        return object;
    }
}
