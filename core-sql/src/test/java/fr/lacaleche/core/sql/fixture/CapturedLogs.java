package fr.lacaleche.core.sql.fixture;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** What slf4j-simple writes, which is on {@code System.err}, until it is closed. */
public final class CapturedLogs implements AutoCloseable {

    private final PrintStream before = System.err;
    private final ByteArrayOutputStream written = new ByteArrayOutputStream();

    public CapturedLogs() {
        System.setErr(new PrintStream(this.written, true, StandardCharsets.UTF_8));
    }

    public String text() {
        return this.written.toString(StandardCharsets.UTF_8);
    }

    public long linesWith(String part) {
        return this.text().lines().filter(line -> line.contains(part)).count();
    }

    @Override
    public void close() {
        System.setErr(this.before);
    }
}
