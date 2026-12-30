package fr.lacaleche.core.redis.packet;

import java.util.UUID;

/**
 * A packet that came from a server.
 *
 * @param from the host of the server that sent it, which is also the channel it listens to
 * @param id   the packet's own, new each time
 */
public record Received<P extends Record>(P packet, String from, UUID id) {
}
