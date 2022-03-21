package fr.lacaleche.core.databases.mysql.morph.interfaces;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.SqlPredicate;

import java.util.stream.Stream;

public interface ISelectQuery<T> extends Query<T> {

    public SqlPredicate<T> getPredicate();

    public Stream<T> stream();
    
}
