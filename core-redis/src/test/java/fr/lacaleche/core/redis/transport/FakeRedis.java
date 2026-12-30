package fr.lacaleche.core.redis.transport;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Predicate;

/** The few commands of Redis the transport uses, on this computer only. */
final class FakeRedis implements AutoCloseable {

    /** Every command, its words joined by spaces, once it is answered. */
    final BlockingQueue<String> answered = new LinkedBlockingQueue<>();

    private final BlockingQueue<String> received = new LinkedBlockingQueue<>();
    private final Map<Socket, Set<String>> clients = new ConcurrentHashMap<>();
    private final ServerSocket server;
    private volatile boolean hangingUp;
    private volatile Predicate<String> held = command -> false;
    private volatile CountDownLatch release = new CountDownLatch(0);

    FakeRedis() throws IOException {
        this.server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        Thread.ofVirtual().start(this::accept);
    }

    int port() {
        return this.server.getLocalPort();
    }

    /** Waits until a command that holds this word is answered. */
    void awaitAnswered(String command, String word) throws InterruptedException {
        await(this.answered, command, word);
    }

    /** Waits for a command that holds this word, answered or not. */
    void awaitReceived(String command, String word) throws InterruptedException {
        await(this.received, command, word);
    }

    /** Answers none of these commands until {@link #release()}: a Redis that hangs. */
    void hold(Predicate<String> commands) {
        this.release = new CountDownLatch(1);
        this.held = commands;
    }

    void release() {
        this.held = command -> false;
        this.release.countDown();
    }

    /** Ends every connection, and each new one at once until told otherwise: a Redis that is not ready. */
    void hangUp(boolean onNewOnes) throws IOException {
        this.hangingUp = onNewOnes;
        for (Socket client : this.clients.keySet()) client.close();
    }

    @Override
    public void close() throws IOException {
        this.server.close();
        this.hangUp(true);
        this.release();
    }

    private void accept() {
        try {
            while (true) {
                Socket client = this.server.accept();
                if (this.hangingUp) {
                    client.close();
                    continue;
                }
                this.clients.put(client, new HashSet<>());
                Thread.ofVirtual().start(() -> this.serve(client));
            }
        } catch (IOException ignored) {
            // Closed by the test.
        }
    }

    private void serve(Socket client) {
        try (client; BufferedReader reader = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8))) {
            for (String header = reader.readLine(); header != null; header = reader.readLine()) {
                List<String> words = new ArrayList<>();
                for (int count = Integer.parseInt(header.substring(1)); count > 0; count--) {
                    reader.readLine();
                    words.add(reader.readLine());
                }
                String command = String.join(" ", words);
                this.received.add(command);
                if (this.held.test(words.getFirst())) this.release.await();
                this.answer(client, words);
                this.answered.add(command);
            }
        } catch (IOException | InterruptedException ignored) {
            // The client left.
        } finally {
            this.clients.remove(client);
        }
    }

    private synchronized void answer(Socket client, List<String> words) throws IOException {
        Set<String> channels = this.clients.getOrDefault(client, new HashSet<>());
        switch (words.getFirst()) {
            case "PING" -> write(client, "+PONG\r\n");
            case "SUBSCRIBE" -> {
                for (String channel : words.subList(1, words.size())) {
                    channels.add(channel);
                    write(client, "*3\r\n" + bulk("subscribe") + bulk(channel) + ":" + channels.size() + "\r\n");
                }
            }
            case "UNSUBSCRIBE" -> {
                for (String channel : words.size() > 1 ? words.subList(1, words.size()) : List.copyOf(channels)) {
                    channels.remove(channel);
                    write(client, "*3\r\n" + bulk("unsubscribe") + bulk(channel) + ":" + channels.size() + "\r\n");
                }
            }
            case "PUBLISH" -> {
                for (Map.Entry<Socket, Set<String>> listener : this.clients.entrySet()) {
                    if (listener.getValue().contains(words.get(1)))
                        write(listener.getKey(), "*3\r\n" + bulk("message") + bulk(words.get(1)) + bulk(words.get(2)));
                }
                write(client, ":1\r\n");
            }
            default -> write(client, "+OK\r\n");
        }
    }

    private static void await(BlockingQueue<String> commands, String command, String word) throws InterruptedException {
        List<String> words;
        do {
            words = List.of(commands.take().split(" "));
        } while (!words.getFirst().equals(command) || !words.contains(word));
    }

    private static String bulk(String text) {
        return "$" + text.getBytes(StandardCharsets.UTF_8).length + "\r\n" + text + "\r\n";
    }

    private static void write(Socket client, String text) throws IOException {
        OutputStream output = client.getOutputStream();
        output.write(text.getBytes(StandardCharsets.UTF_8));
        output.flush();
    }
}
