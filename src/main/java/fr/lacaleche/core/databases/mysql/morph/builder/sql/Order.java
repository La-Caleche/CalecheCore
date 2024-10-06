package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.Query;

public class Order implements Query {

    private final String value;
    private final Direction direction;

    public Order(String value, Direction direction) {
        this.value = value;
        this.direction = direction;
    }

    public String getValue() {
        return value;
    }

    public Direction getDirection() {
        return direction;
    }

    @Override
    public String toQuery() {
        return "%s %s".formatted(this.getValue(), this.getDirection().toString());
    }

    public enum Direction {
        ASC, DESC
    }

}
