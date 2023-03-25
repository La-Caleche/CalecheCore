package fr.lacaleche.core.utils.redis.packet.interfaces;

import java.util.UUID;

public interface IPacketData {

    String id();

    UUID UUID();

    String from();

    <T> T next();

    boolean hasNext();

    String raw();

}
