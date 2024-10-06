package fr.lacaleche.core.databases.generic.interfaces;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;
import fr.lacaleche.core.utils.promises.Default;

import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

public interface IModelFilterBuilder<T extends Model> {

    IModelFilterBuilder<T> model(Class<? extends T> clazz);

    IModelFilterBuilder<T> modelFromUnknown(Class<?> clazz);

    IModelFilterBuilder<T> cache(Predicate<T> predicate);

    IModelFilterBuilder<T> sql(SqlPredicate<T> sqlPredicate);

    IModelFilterBuilder<T> def(Default<T> tDefault);

    IModelFilterBuilder<T> parent(Object parent);

    IModelFilterBuilder<T> disableSql();

    IModelFilterBuilder<T> saveInCache();

    T getOne();

    Stream<T> getN(int n);

    Stream<T> getAll();

    <X extends Throwable> T getOneOrThrow(Supplier<? extends X> exceptionSupplier) throws X;

}
