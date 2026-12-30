package fr.lacaleche.core.sql;

import fr.lacaleche.core.debug.DebugMode;
import fr.lacaleche.core.settings.Secret;
import fr.lacaleche.core.settings.SqlSettings;
import fr.lacaleche.core.sql.fixture.CapturedLogs;
import fr.lacaleche.core.sql.fixture.FakeMySql;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqlConnectionTest {

    private static final Duration SHORT = Duration.ofMillis(100);
    private static final DebugMode PRODUCTION = new DebugMode(false);

    private final List<Connection> closed = new ArrayList<>();
    private final SqlConnection connection = new SqlConnection("localhost:3306/core", PRODUCTION, () -> new FakeMySql().connect(this.closed::add));

    @Test
    void opensOnce() {
        try (this.connection) {
            assertTrue(this.connection.open());
            assertFalse(this.connection.open());
        }
    }

    @Test
    void isReplacedByANewOne() {
        try (this.connection) {
            this.connection.open();
            Connection first = this.connection.get();

            this.connection.replace();

            assertEquals(List.of(first), this.closed);
            assertNotSame(first, this.connection.get());
        }
    }

    /** A query asked meanwhile finds one that is open, whichever it is. */
    @Test
    void opensTheNewOneBeforeItClosesTheOld() {
        List<String> seen = new ArrayList<>();
        SqlConnection[] replaced = {null};
        replaced[0] = new SqlConnection("localhost:3306/core", PRODUCTION, () -> {
            if (!seen.isEmpty()) seen.add("the new one opens, the one in use is closed: " + replaced[0].get().isClosed());
            return new FakeMySql().connect(old -> seen.add("the old one closes, it is the one in use: " + (replaced[0].get() == old)));
        });
        replaced[0].open();
        seen.add("replaced");

        replaced[0].replace();

        assertEquals(List.of("replaced", "the new one opens, the one in use is closed: false", "the old one closes, it is the one in use: false"), seen);
        replaced[0].close();
    }

    @Test
    void keepsTheOneItHasUntilMySqlAnswers() throws SQLException {
        boolean[] stopped = {false};
        try (SqlConnection interrupted = new SqlConnection("localhost:3306/core", PRODUCTION, () -> {
            if (stopped[0]) throw new SQLException("Connection refused");
            return new FakeMySql().connect();
        })) {
            interrupted.open();
            Connection first = interrupted.get();
            stopped[0] = true;
            interrupted.replace();
            assertSame(first, interrupted.get());
            assertFalse(first.isClosed());

            stopped[0] = false;
            interrupted.replace();
            assertNotSame(first, interrupted.get());
            assertTrue(first.isClosed());
        }
    }

    @Test
    void goesOnReplacingAfterADriverThatBreaks() {
        RuntimeException[] problem = {null};
        try (SqlConnection broken = new SqlConnection("localhost:3306/core", PRODUCTION, () -> {
            if (problem[0] != null) throw problem[0];
            return new FakeMySql().connect();
        })) {
            broken.open();
            Connection first = broken.get();

            problem[0] = new IllegalStateException("a bug of the driver");
            broken.replace();
            assertSame(first, broken.get());

            problem[0] = null;
            broken.replace();
            assertNotSame(first, broken.get());
        }
    }

    @Test
    void closesOnceAndForGood() {
        this.connection.open();

        this.connection.close();
        this.connection.close();

        assertEquals(1, this.closed.size());
        assertFalse(this.connection.open());
        this.connection.replace();
        assertEquals(1, this.closed.size());
    }

    @Test
    void closesWithoutHavingOpened() {
        this.connection.close();

        assertEquals(List.of(), this.closed);
    }

    @Test
    void saysToOpenIt() {
        IllegalStateException exception = assertThrows(IllegalStateException.class, this.connection::get);

        assertEquals("The database localhost:3306/core is not open: call open() first, and see that it answers true", exception.getMessage());
    }

    @Test
    void refusesAConnectionThatDoesNotAnswer() throws SQLException {
        FakeMySql mute = new FakeMySql();
        mute.doesNotAnswer();

        try (SqlConnection refused = new SqlConnection("localhost:3306/core", PRODUCTION, () -> mute.connect(this.closed::add))) {
            assertFalse(refused.open());

            assertEquals(1, this.closed.size());
            assertThrows(IllegalStateException.class, refused::get);
        }
    }

    /** The server stops while MySQL is slow to accept. */
    @Test
    void closesTheOneThatOpensTooLate() throws InterruptedException {
        CountDownLatch opening = new CountDownLatch(1);
        CountDownLatch accepted = new CountDownLatch(1);
        SqlConnection late = new SqlConnection("localhost:3306/core", PRODUCTION, () -> {
            opening.countDown();
            SqlConnectionTest.await(accepted);
            return new FakeMySql().connect(this.closed::add);
        });
        boolean[] opened = {true};
        Thread thread = Thread.ofPlatform().start(() -> opened[0] = late.open());
        SqlConnectionTest.await(opening);

        late.close();
        accepted.countDown();
        thread.join();

        assertFalse(opened[0]);
        assertEquals(1, this.closed.size());
        assertEquals(List.of(), SqlConnectionTest.replacementThreads());
    }

    /** With the real driver: MySQL accepts the connection, then says nothing. */
    @Test
    void doesNotWaitForEverForAMySqlThatSaysNothing() throws IOException {
        try (ServerSocket silent = new ServerSocket(0, 1, InetAddress.getLoopbackAddress());
             SqlConnection refused = SqlConnection.mySql(SqlConnectionTest.settings(silent.getLocalPort()), new DebugMode(true))) {
            assertFalse(assertTimeoutPreemptively(Duration.ofSeconds(20), refused::open));
        }
    }

    /** A migration of a large table can take minutes. */
    @Test
    void limitsTheTimeToOpenAndNotTheQueries() throws SQLException {
        FakeMySql mysql = new FakeMySql();
        Properties given = new Properties();

        SqlConnection.openInTime(properties -> {
            given.putAll(properties);
            return mysql.connect();
        }, SqlConnectionTest.settings(3306));

        assertEquals("5000", given.getProperty("connectTimeout"));
        assertEquals("5000", given.getProperty("socketTimeout"));
        assertEquals("pipe", given.getProperty("user"));
        assertEquals("not-to-be-seen", given.getProperty("password"));
        assertEquals(List.of("setNetworkTimeout 0"), mysql.lines());
    }

    @Test
    void doesNotCutAConnectionThatClosesWell() {
        FakeMySql mysql = new FakeMySql();
        SqlConnection connection = new SqlConnection("localhost:3306/core", PRODUCTION, mysql::connect);
        connection.open();

        connection.close();

        assertFalse(mysql.isCut());
    }

    @Test
    void cutsTheQueryThatWouldHoldTheStop() {
        FakeMySql silent = new FakeMySql();
        SqlConnection connection = new SqlConnection("localhost:3306/core", PRODUCTION, () -> silent.connect(closing -> silent.waitUntilCut()), SHORT);
        connection.open();

        assertTimeoutPreemptively(Duration.ofSeconds(10), connection::close);

        assertTrue(silent.isCut());
    }

    /** Its query may never end, and the connection in use can die in its turn. */
    @Test
    void anOldConnectionThatWaitsDoesNotStopTheReplacements() {
        FakeMySql silent = new FakeMySql();
        boolean[] first = {true};
        SqlConnection connection = new SqlConnection("localhost:3306/core", PRODUCTION, () -> {
            if (!first[0]) return new FakeMySql().connect();
            first[0] = false;
            return silent.connect(closing -> silent.waitUntilCut());
        }, SHORT);
        connection.open();

        assertTimeoutPreemptively(Duration.ofSeconds(10), connection::replace);
        Connection second = connection.get();
        connection.replace();
        assertNotSame(second, connection.get());
        assertFalse(silent.isCut());

        connection.close();
        assertTrue(silent.isCut());
    }

    /** The old connection waits for its query, and the server stops meanwhile. */
    @Test
    void stopsWhileAReplacementWaits() {
        FakeMySql silent = new FakeMySql();
        CountDownLatch waits = new CountDownLatch(1);
        boolean[] first = {true};
        SqlConnection connection = new SqlConnection("localhost:3306/core", PRODUCTION, () -> {
            if (!first[0]) return new FakeMySql().connect();
            first[0] = false;
            return silent.connect(closing -> {
                waits.countDown();
                silent.waitUntilCut();
            });
        }, Duration.ofSeconds(1));
        connection.open();
        Thread.ofPlatform().daemon().start(connection::replace);
        SqlConnectionTest.await(waits);

        assertTimeoutPreemptively(Duration.ofSeconds(10), connection::close);

        assertTrue(silent.isCut());
    }

    /** One that a silent MySQL holds would keep the server from ending. */
    @Test
    void replacesOnAThreadThatTheServerDoesNotWaitFor() {
        try (this.connection) {
            this.connection.open();

            assertEquals(List.of(true), SqlConnectionTest.replacementThreads().stream().map(Thread::isDaemon).toList());
        }
    }

    /** With the real driver, on a port of this computer that was just freed: nothing answers there. */
    @Test
    void saysWhereItCannotGoWithoutThePassword() throws IOException {
        SqlSettings settings = SqlConnectionTest.settings(SqlConnectionTest.freePort());

        try (CapturedLogs logs = new CapturedLogs(); Database database = new Database(settings, () -> false, new DebugMode(true))) {
            assertFalse(database.open());

            assertTrue(logs.text().contains("Cannot open the database 127.0.0.1:" + settings.port() + "/core"), logs.text());
            assertTrue(logs.text().contains("CommunicationsException"), logs.text());
            assertFalse(logs.text().contains("not-to-be-seen"));
        }
    }

    @Test
    void theConsoleTellsTheConnectionsInDebugModeOnly() {
        DebugMode debug = new DebugMode(true);
        try (CapturedLogs logs = new CapturedLogs(); SqlConnection told = new SqlConnection("localhost:3306/core", debug, () -> new FakeMySql().connect())) {
            told.open();
            assertEquals(0, logs.linesWith("INFO"), logs.text());

            debug.set(true);
            told.replace();
            told.close();

            assertEquals(1, logs.linesWith("INFO fr.lacaleche.core.sql.SqlConnection - Connected to the database localhost:3306/core"), logs.text());
            assertEquals(1, logs.linesWith("INFO fr.lacaleche.core.sql.SqlConnection - Disconnected from the database localhost:3306/core"), logs.text());
        }
    }

    @Test
    void asksForThePublicKeyOnADevelopersComputerOnly() {
        SqlSettings settings = new SqlSettings("db", 3307, "core", "pipe", new Secret("not-to-be-seen"));

        assertEquals("jdbc:mysql://db:3307/core?useSSL=false", SqlConnection.url(settings, false));
        assertEquals("jdbc:mysql://db:3307/core?useSSL=false&allowPublicKeyRetrieval=true", SqlConnection.url(settings, true));
    }

    private static SqlSettings settings(int port) {
        return new SqlSettings("127.0.0.1", port, "core", "pipe", new Secret("not-to-be-seen"));
    }

    private static List<Thread> replacementThreads() {
        return Thread.getAllStackTraces().keySet().stream().filter(thread -> thread.getName().equals("sql-connection")).toList();
    }

    private static void await(CountDownLatch latch) {
        try {
            assertTrue(latch.await(10, TimeUnit.SECONDS));
        } catch (InterruptedException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private static int freePort() throws IOException {
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        }
    }
}
