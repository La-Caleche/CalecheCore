package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.Query;

public class Limit implements Query {

    private final int value;

    public Limit(int value) {
        this.value = value;
    }

    public int getLimit() {
        return value;
    }

    @Override
    public String toQuery() {
        return String.valueOf(this.getLimit());
    }

}
