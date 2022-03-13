package fr.lacaleche.core.databases.generic;

import com.mysql.cj.xdevapi.ClientImpl;
import dev.morphia.query.FindOptions;
import dev.morphia.query.MorphiaCursor;
import dev.morphia.query.Query;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.generic.interfaces.IModelFilter;
import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mongodb.MongoDatabase;
import fr.lacaleche.core.databases.mongodb.models.MongoModel;
import fr.lacaleche.core.databases.mysql.SqlDatabase;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.promises.Default;
import fr.lacaleche.core.databases.mongodb.models.interfaces.IMongoModel;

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
            if (core.getDatabase() instanceof MongoDatabase) {
                object = ((MongoDatabase) core.getDatabase()).getDatastore().find(clazz).stream().filter(predicate).findFirst().orElse(null);
            } else if (core.getDatabase() instanceof SqlDatabase) {
                object = ((SqlDatabase) core.getDatabase()).getDatastore().find(clazz).stream().filter(predicate).findFirst().orElse(null);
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

}
