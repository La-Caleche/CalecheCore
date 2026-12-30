package fr.lacaleche.core.sql.morph.builder;

/** A column of a new row. */
public class Insert extends KeyValue {

    public Insert(String key, Object value) {
        super(key, value);
    }

    @Override
    public String toQuery() {
        return this.getKey();
    }
}
