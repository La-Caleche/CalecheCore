package fr.lacaleche.core.databases.mysql.morph.builder.sql;

import java.util.List;

public class Where extends KeyValue {

    public Where(String key, Object value) {
        super(key, value);
    }

    @Override
    public String toQuery() {
        return "%s = ?".formatted(this.getKey());
    }

    public static class In extends Where {

        public In(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            if (!(this.getValue() instanceof List<?> list)) return "%s IN (?)".formatted(this.getValue());
            if (list.isEmpty()) return "%s IN ()".formatted(this.getKey());
            return "%s IN (%s)".formatted(this.getKey(), "?, ".repeat(list.size() - 1) + "?");
        }
    }

    public static class IsNull extends Where {

        public IsNull(String key) {
            super(key, null);
        }

        @Override
        public String toQuery() {
            return "%s IS NULL".formatted(this.getKey());
        }
    }

    public static class Like extends Where {

        public Like(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return "%s LIKE ?".formatted(this.getKey());
        }
    }

    public static class Not extends Where {
        public Not(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return "%s IS NOT ?".formatted(this.getKey());
        }
    }

    public static class NotNull extends Where {
        public NotNull(String key) {
            super(key, null);
        }

        @Override
        public String toQuery() {
            return "%s IS NOT NULL".formatted(this.getKey());
        }
    }

    public static class NotLike extends Where {
        public NotLike(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return "%s NOT LIKE ?".formatted(this.getKey());
        }
    }

    public static class NotIn extends Where {
        public NotIn(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            if (!(this.getValue() instanceof List<?> list)) return "%s NOT IN (?)".formatted(this.getValue());
            if (list.isEmpty()) return "%s NOT IN ()".formatted(this.getKey());
            return "%s NOT IN (%s)".formatted(this.getKey(), "?, ".repeat(list.size() - 1) + "?");
        }
    }

    public static class NotEqual extends Where {
        public NotEqual(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return "%s != ?".formatted(this.getKey());
        }
    }

}
