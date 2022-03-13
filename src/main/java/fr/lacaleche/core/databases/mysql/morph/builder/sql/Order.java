package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.Query;

public class Order implements Query {

    private String value;
    private Direction direction;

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

    public static enum Direction {
        ASC, DESC
    }

}
