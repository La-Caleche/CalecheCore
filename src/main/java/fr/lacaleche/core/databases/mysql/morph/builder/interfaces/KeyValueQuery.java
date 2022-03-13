package fr.lacaleche.core.databases.mysql.morph.builder.interfaces;

public interface KeyValueQuery extends Query {

    public String getKey();

    public Object getValue();



}
