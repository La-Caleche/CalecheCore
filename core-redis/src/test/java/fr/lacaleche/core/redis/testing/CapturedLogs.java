package fr.lacaleche.core.redis.testing;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** What slf4j-simple writes, which is on {@code System.err}, until it is closed. */
public final class CapturedLogs implements AutoCloseable {

    private final PrintStream before = System.err;
    private final Written written;

    public CapturedLogs() {
        this("", () -> { });
    }

    /** Runs this when the code first says this part, on its thread and before its next line. */
    public CapturedLogs(String part, Runnable action) {
        this.written = new Written(part, action);
        System.setErr(new PrintStream(this.written, true, StandardCharsets.UTF_8));
    }

    public String text() {
        return this.written.toString(StandardCharsets.UTF_8);
    }

    public long linesWith(String part) {
        return this.text().lines().filter(line -> line.contains(part)).count();
    }

    /** Waits for a thread of the code to say it. */
    public void await(String part) throws InterruptedException {
        this.written.await(part);
    }

    @Override
    public void close() {
        System.setErr(this.before);
    }

    private static final class Written extends ByteArrayOutputStream {

        private final String part;
        private final Runnable action;
        private boolean said;

        private Written(String part, Runnable action) {
            this.part = part;
            this.action = action;
        }

        @Override
        public synchronized void write(byte[] bytes, int offset, int length) {
            super.write(bytes, offset, length);
            this.notifyAll();
            if (this.said || !this.toString(StandardCharsets.UTF_8).contains(this.part)) return;

            this.said = true;
            this.action.run();
        }

        private synchronized void await(String part) throws InterruptedException {
            while (!this.toString(StandardCharsets.UTF_8).contains(part)) this.wait();
        }
    }
}
