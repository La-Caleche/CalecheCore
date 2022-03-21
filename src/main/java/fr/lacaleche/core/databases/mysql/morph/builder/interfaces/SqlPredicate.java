package fr.lacaleche.core.databases.mysql.morph.builder.interfaces;

import fr.lacaleche.core.databases.mysql.morph.builder.SqlQueryBuilder;
import fr.lacaleche.core.databases.mysql.morph.builder.builders.SelectQueryBuilder;

public interface SqlPredicate<T> {

    public void resolve(SelectQueryBuilder<T> sqlBuilder);

}
