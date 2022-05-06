package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacket;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketBuilder;

public abstract class PacketImpl implements IPacket {

    private IPacketBuilder builder;

    @Override
    public IPacketBuilder getBuilder() {
        if (builder == null) builder = new PacketBuilder();
        return builder;
    }
    
    @Override
    public String id() {
        if (this.getClass().isAnnotationPresent(Packet.class)) {
            return this.getClass().getAnnotation(Packet.class).name();
        } else throw new RuntimeException("Packet not annotated");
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
