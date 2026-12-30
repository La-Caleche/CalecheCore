package fr.lacaleche.core.sql.morph.builder;

import java.util.List;

/** A condition on a column: equal to a value, or one of the classes inside. The value must not be null. */
public class Where extends KeyValue {

    public Where(String key, Object value) {
        super(key, value);
    }

    @Override
    public String toQuery() {
        return this.getKey() + " = ?";
    }

    private static String placeholders(Object values) {
        return "?, ".repeat(((List<?>) values).size()).replaceFirst(", $", "");
    }

    /** MySQL refuses an empty list. */
    public static class In extends Where {

        public In(String key, List<?> values) {
            super(key, values);
        }

        @Override
        public String toQuery() {
            return "%s IN (%s)".formatted(this.getKey(), Where.placeholders(this.getValue()));
        }
    }

    /** MySQL refuses an empty list. */
    public static class NotIn extends Where {

        public NotIn(String key, List<?> values) {
            super(key, values);
        }

        @Override
        public String toQuery() {
            return "%s NOT IN (%s)".formatted(this.getKey(), Where.placeholders(this.getValue()));
        }
    }

    public static class IsNull extends Where {

        public IsNull(String key) {
            super(key, null);
        }

        @Override
        public String toQuery() {
            return this.getKey() + " IS NULL";
        }
    }

    public static class NotNull extends Where {

        public NotNull(String key) {
            super(key, null);
        }

        @Override
        public String toQuery() {
            return this.getKey() + " IS NOT NULL";
        }
    }

    public static class Like extends Where {

        public Like(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return this.getKey() + " LIKE ?";
        }
    }

    public static class NotLike extends Where {

        public NotLike(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return this.getKey() + " NOT LIKE ?";
        }
    }

    /** For a flag: MySQL only takes true, false or unknown after {@code IS NOT}. {@link NotEqual} takes any value. */
    public static class Not extends Where {

        public Not(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return this.getKey() + " IS NOT ?";
        }
    }

    public static class NotEqual extends Where {

        public NotEqual(String key, Object value) {
            super(key, value);
        }

        @Override
        public String toQuery() {
            return this.getKey() + " != ?";
        }
    }
}
