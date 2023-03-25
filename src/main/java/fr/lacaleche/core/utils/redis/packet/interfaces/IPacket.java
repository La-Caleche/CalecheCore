package fr.lacaleche.core.utils.redis.packet.interfaces;

import java.util.UUID;

public interface IPacket {

    String id();

    UUID UUID();
    
    void read(IPacketData data);

    void setFrom(String from);

    String write();

    Object handle();

    IPacketBuilder getBuilder();

    IPacketBuilder buildDefault();

    StringBuilder build();

}
