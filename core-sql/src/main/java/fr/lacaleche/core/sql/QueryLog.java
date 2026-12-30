package fr.lacaleche.core.sql;

import fr.lacaleche.core.debug.DebugMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Shows the queries to a developer, each on one line: {@code warps, 1.4 ms: SELECT * FROM warps WHERE host = ? [build-1]}.
 * What is long is cut, unless the debug mode is on.
 */
public final class QueryLog {

    private static final Logger LOGGER = LoggerFactory.getLogger(QueryLog.class);
    private static final int LONGEST_QUERY = 500;
    private static final int LONGEST_VALUE = 60;
    private static final int MOST_VALUES = 20;
    /** What starts a line or a colour, or shows nothing. */
    private static final Pattern CONTROL = Pattern.compile("[\\p{Cc}\\u2028\\u2029]");
    private static final double NANOS_PER_MILLI = 1_000_000;

    private final DebugMode debug;

    QueryLog(DebugMode debug) {
        this.debug = debug;
    }

    /**
     * Sends a query and shows it, once MySQL has answered or refused. Those of the builders come here by themselves: this is for one
     * that goes through {@link Database#connection}.
     *
     * @param table  the one it is about, null when nobody knows
     * @param values those of its question marks, in their order
     */
    public <T> T send(String table, String query, List<?> values, Sending<T> sending) throws SQLException {
        Level level = this.debug.level();
        if (!LOGGER.isEnabledForLevel(level)) return sending.send();

        String took = "failed after ";
        long start = System.nanoTime();
        try {
            T answer = sending.send();
            took = "";
            return answer;
        } finally {
            double millis = (System.nanoTime() - start) / NANOS_PER_MILLI;
            LOGGER.atLevel(level).log("{}{}{}: {} [{}]", table == null ? "" : table + ", ", took, String.format(Locale.ROOT, "%.1f ms", millis),
                    this.shown(query.strip().replaceAll("\\s+", " "), LONGEST_QUERY), this.text(values));
        }
    }

    private String text(List<?> values) {
        int shown = this.debug.showsDetails() ? values.size() : Math.min(values.size(), MOST_VALUES);
        String text = values.subList(0, shown).stream().map(this::text).collect(Collectors.joining(", "));
        return shown == values.size() ? text : "%s, and %d more".formatted(text, values.size() - shown);
    }

    private String text(Object value) {
        if (value instanceof byte[] bytes) return bytes.length + " bytes";
        try {
            return this.shown(String.valueOf(value), LONGEST_VALUE);
        } catch (RuntimeException exception) { // The query is not at fault: what it gives, or its own failure, comes first.
            return "a %s that cannot be written".formatted(value.getClass().getName());
        }
    }

    /** On one line and without the codes of a colour, whatever a player typed. */
    private String shown(String text, int longest) {
        if (this.debug.showsDetails() || text.length() <= longest) return QueryLog.printable(text);
        return "%s... (%d characters)".formatted(QueryLog.printable(text.substring(0, longest)), text.length());
    }

    private static String printable(String text) {
        return CONTROL.matcher(text).replaceAll(found -> Matcher.quoteReplacement("\\u%04x".formatted((int) found.group().charAt(0))));
    }

    /** What sends the query, and gives its answer. */
    @FunctionalInterface
    public interface Sending<T> {

        T send() throws SQLException;
    }
}
