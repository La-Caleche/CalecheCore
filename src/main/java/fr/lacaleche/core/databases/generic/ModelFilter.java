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
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ModelFilter<T extends Model> implements IModelFilter<T> {

    @Override
    public Stream<T> getFromCache(Class<T> clazz, Predicate<T> predicate) {
        Collection<T> cachedModel = CalecheCore.get().getModelManager().get(clazz);
        Stream<T> objects = cachedModel.stream();
        objects = objects.filter(predicate);
        return objects;
    }

    @Override
    public boolean checkCache(Class<T> clazz, Predicate<T> predicate) {
        return this.getFromCache(clazz, predicate).findAny().isPresent();
    }

    @Override
    public Stream<T> list(Class<T> clazz, Predicate<T> predicate) {
        CalecheCore core = CalecheCore.get();
        List<T> objects = Collections.emptyList();

        if (core.getDatabase() instanceof SqlDatabase) {
            ISelectQuery<T> query = ((SqlDatabase) core.getDatabase()).getDatastore().find(clazz);
            objects = query.stream().filter(predicate).collect(Collectors.toList());
            query.close();
        }

        return objects.stream();
    }

    @Override
    public T find(Class<T> clazz, Predicate<T> predicate) {
        Stream<T> objects = this.getFromCache(clazz, predicate);
        T object = objects.filter(predicate).findFirst().orElse(null);

        if (object == null) {
            objects = this.list(clazz, predicate);
            object = objects.findFirst().orElse(null);

            if (object != null) {
                ((Model) object).insert();
            }
        }

        if (object != null) object.cancelExpiration();

        return object;
    }

    @Override
    public T findOrDefault(Class<T> clazz, Predicate<T> predicate, Default<T> def) {
        T object = this.find(clazz, predicate);

        if (object == null) {
            object = def.resolve();
        }

        return object;
    }

    // Sql

    @Override
    public Stream<T> listWithSql(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate) {
        CalecheCore core = CalecheCore.get();
        List<T> objects = Collections.emptyList();

        if (core.getDatabase() instanceof SqlDatabase) {
            ISelectQuery<T> query = ((SqlDatabase) core.getDatabase()).getDatastore().find(clazz, sqlPredicate);
            objects = query.stream().filter(predicate).collect(Collectors.toList());
            query.close();
        }

        return objects.stream();
    }

    @Override
    public T findWithSql(Class<T> clazz, Predicate<T> predicate, SqlPredicate<T> sqlPredicate) {
        Stream<T> objects = this.getFromCache(clazz, predicate);
        T object = objects.filter(predicate).findFirst().orElse(null);

        if (object == null) {
            objects = this.listWithSql(clazz, predicate, sqlPredicate);
            object = objects.findFirst().orElse(null);

            if (object != null) {
                ((Model) object).insert();
            }
        }

        if (object != null) object.cancelExpiration();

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
