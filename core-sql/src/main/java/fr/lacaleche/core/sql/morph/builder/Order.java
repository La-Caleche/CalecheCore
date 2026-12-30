package fr.lacaleche.core.sql.morph.builder;

public record Order(String column, Direction direction) {

    public String toQuery() {
        return this.column + " " + this.direction;
    }

    public enum Direction {
        ASC,
        DESC
    }
}
