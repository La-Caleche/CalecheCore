package fr.lacaleche.core.databases.mysql.morph.builder.interfaces;

import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;

public interface SqlPredicate<T> {

    void resolve(SelectQueryBuilder<T> sqlBuilder);

}
