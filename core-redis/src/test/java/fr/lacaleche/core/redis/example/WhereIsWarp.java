package fr.lacaleche.core.redis.example;

import fr.lacaleche.core.redis.packet.Packet;
import fr.lacaleche.core.redis.request.Request;
import fr.lacaleche.core.serial.type.SerialName;

/** Asks a server for the place of one of its warps. */
@Packet("WhereIsWarpPacket")
@SerialName("fr.lacaleche.core.redis.example.WhereIsWarp")
public record WhereIsWarp(String warp) implements Request<WarpPlace> {
}
