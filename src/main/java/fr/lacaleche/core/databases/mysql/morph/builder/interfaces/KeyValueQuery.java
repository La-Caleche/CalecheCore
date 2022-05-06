package fr.lacaleche.core.databases.mysql.morph.builder.interfaces;

public interface KeyValueQuery extends Query {

    String getKey();

    Object getValue();



}
