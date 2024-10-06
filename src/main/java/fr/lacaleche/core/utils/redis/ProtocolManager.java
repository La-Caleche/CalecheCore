package fr.lacaleche.core.utils.redis;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.redis.exceptions.BadPacketException;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;

public class ProtocolManager {

    private BiMap<String, Class<? extends PacketImpl>> packets;

    public ProtocolManager() {
        packets = HashBiMap.create();
    }

    public BiMap<String, Class<? extends PacketImpl>> getPackets() {
        return packets;
    }

    public Class<? extends PacketImpl> getPacketFor(String packetId) throws BadPacketException {
        if (this.getPackets().containsKey(packetId)) return this.getPackets().get(packetId);
        else throw new BadPacketException(packetId);
    }

    public boolean packetRegistered(String packet) {
        return this.getPackets().containsKey(packet);
    }

    public boolean packetRegistered(Class<? extends PacketImpl> packet) {
        return this.getPackets().containsKey(this.packetNameForClass(packet))
                || this.getPackets().inverse().containsKey(packet);
    }

    public String getPacketNameFor(PacketImpl packet) throws BadPacketException {
        Class<? extends PacketImpl> packetClass = packet.getClass();
        if (this.getPackets().inverse().containsKey(packetClass))
            return this.getPackets().inverse().get(packetClass);
        else throw new BadPacketException(packetClass);
    }

    public boolean registerPacket(Class<? extends PacketImpl> packet) {
        if (this.packetRegistered(packet))
            return false;
        this.getPackets().put(this.packetNameForClass(packet), packet);
        return true;
    }

    public String packetNameForClass(Class<? extends PacketImpl> packet) {
        if (packet.isAnnotationPresent(Packet.class))
            return packet.getAnnotation(Packet.class).name();
        else throw new IllegalArgumentException("Packet class must be annotated with @Packet");
    }

}
