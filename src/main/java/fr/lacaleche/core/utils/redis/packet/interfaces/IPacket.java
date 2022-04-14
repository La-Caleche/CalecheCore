package fr.lacaleche.core.utils.redis.packet.interfaces;

public interface IPacket {

    String id();
    
    void read(String[] data);

    String write();

    Object handle();

    IPacketBuilder getBuilder();

    StringBuilder build();

}
