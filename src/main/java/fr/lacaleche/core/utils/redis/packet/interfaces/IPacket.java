package fr.lacaleche.core.utils.redis.packet.interfaces;

import java.util.UUID;

public interface IPacket {

    String id();

    UUID getUUID();
    
    void setFrom(String from);

    String getFrom();

    String write();

}
