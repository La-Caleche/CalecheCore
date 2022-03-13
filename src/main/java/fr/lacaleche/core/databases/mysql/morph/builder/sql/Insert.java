package fr.lacaleche.core.databases.mysql.morph.builder.sql;

public class Insert extends KeyValue {

    public Insert(String key, Object value) {
        super(key, value);
    }

    @Override
    public String toQuery() {
        return this.getKey();
    }
}
