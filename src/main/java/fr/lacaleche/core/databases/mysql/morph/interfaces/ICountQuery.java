package fr.lacaleche.core.databases.mysql.morph.interfaces;

public interface ICountQuery<T> extends Query<T> {

    int count();

}
