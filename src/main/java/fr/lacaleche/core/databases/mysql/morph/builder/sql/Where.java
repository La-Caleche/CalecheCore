package fr.lacaleche.core.databases.mysql.morph.builder.sql;

public class Where extends KeyValue {

    public Where(String key, Object value) {
        super(key, value);
    }

    @Override
    public String toQuery() {
        return "%s = ?".formatted(this.getKey());
    }
}
