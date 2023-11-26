package fr.lacaleche.core.databases.mysql.morph.parser.strategy.strategies;

import fr.lacaleche.core.databases.mysql.morph.parser.strategy.interfaces.SqlStrategy;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public class LdtStrategy implements SqlStrategy<Timestamp, LocalDateTime> {

    @Override
    public boolean supports(Class<?> clazz) {
        return Timestamp.class.isAssignableFrom(clazz) || LocalDateTime.class.isAssignableFrom(clazz);
    }

    @Override
    public Timestamp toDatabase(Object javaObject) {
        if (!(javaObject instanceof LocalDateTime localDateTime)) return null;
        return Timestamp.valueOf(localDateTime);
    }

    @Override
    public LocalDateTime fromDatabase(Object dbObject) {
        if (!(dbObject instanceof Timestamp timestamp)) return null;
        return timestamp.toLocalDateTime();
    }

}
