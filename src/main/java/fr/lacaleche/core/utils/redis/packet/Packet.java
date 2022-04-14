package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.utils.redis.packet.interfaces.IPacket;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketBuilder;

public abstract class Packet implements IPacket {

    private IPacketBuilder builder;

    @Override
    public IPacketBuilder getBuilder() {
        if (builder == null) builder = new PacketBuilder();
        return builder;
    }
    
    @Override
    public String id() {
        return this.getClass().getSimpleName();
    }
    
    @Override
    public StringBuilder build() {
        return getBuilder().getStringBuilder();
    }

    @Override
    public void read(String[] data) {}

    @Override
    public String write() {
        return null;
    }

    @Override
    public Object handle() {
        return null;
    }

}
