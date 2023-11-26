package fr.lacaleche.core.databases.mysql.morph.parser.strategy.interfaces;

public interface SqlStrategy<R, T> {

    boolean supports(Class<?> clazz);

    R toDatabase(Object javaObject);

    T fromDatabase(Object dbObject);

}
