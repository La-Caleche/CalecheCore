package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import java.util.List;

public class WhereIn extends KeyValue {

    public WhereIn(String key, Object value) {
        super(key, value);
    }

    @Override
    public String toQuery() {
        if (!(this.getValue() instanceof List<?> list)) return "%s IN (?)".formatted(this.getValue());
        if (list.size() == 0) return "%s IN ()".formatted(this.getKey());
        return "%s IN (%s)".formatted(this.getKey(), "?, ".repeat(list.size() - 1) + "?");
    }
}
