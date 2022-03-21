package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.Query;

public class Limit implements Query {

    private int limit;

    public Limit(int limit) {
        this.limit = limit;
    }

    public int getLimit() {
        return limit;
    }

    @Override
    public String toQuery() {
        return "%d".formatted(this.getLimit());
    }

}
