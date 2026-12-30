package fr.lacaleche.core.sql.fixture;

import java.io.ByteArrayInputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

/**
 * A MySQL that is not there. It writes down each text it is given and its parameters, and answers with the rows
 * prepared for them: none when nothing was prepared.
 */
public final class FakeMySql {

    /** The dates of the tests are before it: a later one is the time of the run, and is written {@code <now>}. */
    private static final Timestamp TESTS_ARE_BEFORE = Timestamp.valueOf("2026-01-01 00:00:00");

    private final List<String> trace = new ArrayList<>();
    private final Map<String, List<Map<String, Object>>> rows = new HashMap<>();
    private final Map<String, String> failures = new HashMap<>();
    private int lastKey;
    private int openStatements;
    private boolean rowsRefuseToClose;
    private boolean answers = true;
    private final CountDownLatch cut = new CountDownLatch(1);

    /**
     * The query does not fail any more, when it did.
     *
     * @param parameters what the query is sent with, or null when they do not matter
     */
    @SafeVarargs
    public final void answer(String query, List<?> parameters, Map<String, Object>... rows) {
        this.rows.put(FakeMySql.key(query, parameters), List.of(rows));
        this.failures.remove(query);
    }

    public void fail(String query, String reason) {
        this.failures.put(query, reason);
    }

    /** Accepts the connections, then nothing. */
    public void doesNotAnswer() {
        this.answers = false;
    }

    /** What the driver does when it closes a connection whose query has no answer: it waits, until the connection is cut. */
    public void waitUntilCut() {
        try {
            this.cut.await();
        } catch (InterruptedException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public boolean isCut() {
        return this.cut.getCount() == 0;
    }

    /** As when the connection is lost while they are read. */
    public void rowsRefuseToClose() {
        this.rowsRefuseToClose = true;
    }

    /** The id of the next inserted row is the one after it. */
    public void lastKey(int lastKey) {
        this.lastKey = lastKey;
    }

    public void write(String line) {
        this.trace.add(line);
    }

    public void forget() {
        this.trace.clear();
    }

    public List<String> lines() {
        return List.copyOf(this.trace);
    }

    public int openStatements() {
        return this.openStatements;
    }

    /** A row, column after column: {@code row("id", 1, "name", "spawn")}. */
    public static Map<String, Object> row(Object... columns) {
        Map<String, Object> row = new HashMap<>();
        for (int i = 0; i < columns.length; i += 2) row.put((String) columns[i], columns[i + 1]);
        return row;
    }

    public Connection connect() {
        return this.connect(closed -> { });
    }

    public Connection connect(Consumer<Connection> onClose) {
        boolean[] closed = {false};
        return FakeMySql.proxy(Connection.class, (self, method, arguments) -> switch (method.getName()) {
            case "prepareStatement" -> this.prepare((String) arguments[0]);
            case "isValid" -> this.answers && !closed[0];
            case "isClosed" -> closed[0];
            case "close" -> {
                closed[0] = true;
                onClose.accept((Connection) self);
                yield null;
            }
            case "setNetworkTimeout" -> {
                this.trace.add("setNetworkTimeout " + arguments[1]);
                yield null;
            }
            case "abort" -> {
                this.cut.countDown();
                yield null;
            }
            default -> throw new UnsupportedOperationException("Connection." + method.getName());
        });
    }

    private PreparedStatement prepare(String query) {
        this.trace.add("prepare " + query);
        this.openStatements++;

        List<Object> parameters = new ArrayList<>();
        ResultSet[] result = {null};
        boolean[] closed = {false};
        return FakeMySql.proxy(PreparedStatement.class, (self, method, arguments) -> switch (method.getName()) {
            case "setString", "setObject" -> {
                this.trace.add("    " + method.getName() + " " + arguments[0] + " " + FakeMySql.shown(arguments[1]));
                parameters.add(arguments[1]);
                yield null;
            }
            case "executeQuery" -> {
                this.trace.add("    executeQuery");
                yield this.query(query, parameters);
            }
            case "executeUpdate" -> {
                this.trace.add("    executeUpdate");
                this.failWhenAsked(query);
                yield 1;
            }
            case "execute" -> {
                this.trace.add("    execute");
                this.failWhenAsked(query);
                boolean reads = query.toLowerCase(Locale.ROOT).startsWith("select");
                if (reads) result[0] = this.query(query, parameters);
                yield reads;
            }
            case "getResultSet" -> result[0];
            case "getGeneratedKeys" -> this.resultSet(List.of(FakeMySql.row("1", ++this.lastKey)));
            case "close" -> {
                if (!closed[0]) this.openStatements--;
                closed[0] = true;
                yield null;
            }
            default -> throw new UnsupportedOperationException("PreparedStatement." + method.getName());
        });
    }

    private ResultSet query(String query, List<Object> parameters) throws SQLException {
        this.failWhenAsked(query);
        List<Map<String, Object>> exact = this.rows.get(FakeMySql.key(query, parameters));
        return this.resultSet(exact != null ? exact : this.rows.getOrDefault(FakeMySql.key(query, null), List.of()));
    }

    private void failWhenAsked(String query) throws SQLException {
        if (this.failures.containsKey(query)) throw new SQLException(this.failures.get(query));
    }

    private ResultSet resultSet(List<Map<String, Object>> rows) {
        int[] at = {-1};
        return FakeMySql.proxy(ResultSet.class, (self, method, arguments) -> switch (method.getName()) {
            case "next" -> ++at[0] < rows.size();
            case "close" -> {
                if (this.rowsRefuseToClose) throw new SQLException("Communications link failure");
                yield null;
            }
            case "getObject" -> FakeMySql.value(rows.get(at[0]), arguments[0]);
            case "getString" -> {
                Object value = FakeMySql.value(rows.get(at[0]), arguments[0]);
                yield value == null ? null : value.toString();
            }
            case "getInt" -> FakeMySql.value(rows.get(at[0]), arguments[0]) instanceof Number number ? number.intValue() : 0;
            case "getBlob" -> FakeMySql.blob((byte[]) FakeMySql.value(rows.get(at[0]), arguments[0]));
            default -> throw new UnsupportedOperationException("ResultSet." + method.getName());
        });
    }

    private static Object value(Map<String, Object> row, Object column) throws SQLException {
        if (!row.containsKey(column.toString())) throw new SQLException("Column '" + column + "' not found.");
        return row.get(column.toString());
    }

    private static Blob blob(byte[] bytes) {
        return FakeMySql.proxy(Blob.class, (self, method, arguments) -> new ByteArrayInputStream(bytes));
    }

    private static String shown(Object value) {
        if (value == null) return "null";
        if (value instanceof Timestamp timestamp && timestamp.after(TESTS_ARE_BEFORE)) return "Timestamp <now>";
        // Its own text names the time zone of the computer. This one is the hour the test wrote, wherever it runs.
        if (value.getClass() == Date.class) return "Date " + new Timestamp(((Date) value).getTime());
        if (value instanceof ByteArrayInputStream stream) return "ByteArrayInputStream of " + stream.available() + " bytes";
        if (value instanceof List<?>) return "List " + value;
        return value.getClass().getSimpleName() + " " + value;
    }

    private static String key(String query, List<?> parameters) {
        return parameters == null ? query : query + " " + parameters;
    }

    private static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(FakeMySql.class.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
