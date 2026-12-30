package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.redis.packet.Packet;
import fr.lacaleche.core.serial.type.SerialName;

/** Said to every server when a warp changes its place. */
@Packet("WarpMovedPacket")
@SerialName("fr.lacaleche.core.redis.example.WarpMoved")
public record WarpMoved(String warp, WarpPlace place) {
}
