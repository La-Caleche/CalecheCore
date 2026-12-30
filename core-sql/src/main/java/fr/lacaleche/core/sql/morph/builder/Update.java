package fr.lacaleche.core.sql.morph.builder;

/** A column of a row that changes. */
public class Update extends KeyValue {

    public Update(String key, Object value) {
        super(key, value);
    }

    @Override
    public String toQuery() {
        return "`%s` = ?".formatted(this.getKey());
    }
}
