package fr.lacaleche.core.databases.mysql.morph.parser.strategy.strategies;

import fr.lacaleche.core.databases.mysql.morph.parser.strategy.interfaces.SqlStrategy;

public class DefaultStrategy implements SqlStrategy<Object, Object> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz != null;
    }

    @Override
    public Object toDatabase(Object javaObject) {
        return javaObject;
    }

    @Override
    public Object fromDatabase(Object dbObject) {
        return dbObject;
    }

}
