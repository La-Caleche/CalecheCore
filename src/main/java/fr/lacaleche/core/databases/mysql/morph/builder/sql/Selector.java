package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import fr.lacaleche.core.databases.mysql.morph.builder.interfaces.Query;

public class Selector implements Query {

    private final String value;
    private String alias;

    public Selector(String value) {
        this.value = value;
    }

    public Selector as(String alias) {
        this.alias = alias;
        return this;
    }

    public String getValue() {
        return value;
    }

    public String getAlias() {
        return alias;
    }

    @Override
    public String toQuery() {
        return this.getValue() + (this.getAlias() != null ? " AS " + this.getAlias() : "");
    }

}
