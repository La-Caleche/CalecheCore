package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacket;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketBuilder;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;

import java.util.UUID;

public abstract class PacketImpl implements IPacket {

    private IPacketBuilder builder;
    private UUID uuid;
    private String from;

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
    public UUID UUID() {
        if (uuid == null) uuid = UUID.randomUUID();
        return uuid;
    }

    @Override
    public void setFrom(String from) {
        this.from = from;
    }

    @Override
    public IPacketBuilder buildDefault() {
        return getBuilder().build(id()).build(UUID()).build(this.from == null || this.from.isEmpty() ? Core.get().getHost() : this.from);
    }

    @Override
    public StringBuilder build() {
        return getBuilder().getStringBuilder();
    }

    @Override
    public void read(IPacketData data) {}

    @Override
    public String write() {
        return null;
    }

    @Override
    public Object handle() {
        return null;
    }

}
