package fr.lacaleche.core.redis.transport;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

/** Servers that hear each other at once, on the thread that speaks. */
public final class MemoryNetwork {

    private final List<Node> nodes = new ArrayList<>();
    private final List<String> texts = new ArrayList<>();

    public Transport join() {
        Node node = new Node();
        this.nodes.add(node);
        return node;
    }

    /** Every text sent, in order. */
    public List<String> texts() {
        return this.texts;
    }

    public void send(String channel, String text) {
        this.texts.add(text);
        List.copyOf(this.nodes).forEach(node -> node.receive(channel, text));
    }

    private final class Node implements Transport {

        private final Set<String> channels = new HashSet<>();
        private BiConsumer<String, String> reader;

        @Override
        public void publish(String channel, String text) {
            MemoryNetwork.this.send(channel, text);
        }

        @Override
        public void listen(BiConsumer<String, String> reader) {
            this.reader = reader;
        }

        @Override
        public void subscribe(String channel) {
            this.channels.add(channel);
        }

        @Override
        public void unsubscribe(String channel) {
            this.channels.remove(channel);
        }

        @Override
        public void close() {
            MemoryNetwork.this.nodes.remove(this);
        }

        private void receive(String channel, String text) {
            if (this.channels.contains(channel)) this.reader.accept(channel, text);
        }
    }
}
