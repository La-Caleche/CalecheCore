package fr.lacaleche.core.databases.mysql.morph.parser.interfaces;

public interface ClassMatcher<T> {

    T match(Class<?> s);

}
