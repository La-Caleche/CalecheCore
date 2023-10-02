package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacket;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;
import fr.lacaleche.core.utils.serializer.annotations.Serializer;

import java.util.UUID;

@Serializer(variables = {"id", "uuid", "from"})
public abstract class PacketImpl implements IPacket {

    private UUID uuid;
    private String from;

    public PacketImpl() {
        this.uuid = UUID.randomUUID();
        this.from = Core.get().getHost();
    }

    @Override
    public String id() {
        if (this.getClass().isAnnotationPresent(Packet.class)) {
            return this.getClass().getAnnotation(Packet.class).name();
        } else throw new RuntimeException("Packet not annotated");
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }

    @Override
    public void setFrom(String from) {
        this.from = from;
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
