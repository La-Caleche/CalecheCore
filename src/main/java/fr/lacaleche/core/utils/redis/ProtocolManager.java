package fr.lacaleche.core.utils.redis;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.redis.exceptions.BadPacketException;
import fr.lacaleche.core.utils.redis.packet.Packet;

public class ProtocolManager {

    private BiMap<String, Class<? extends Packet>> packets;

    public ProtocolManager() {
        packets = HashBiMap.create();
    }

    public BiMap<String, Class<? extends Packet>> getPackets() {
        return packets;
    }

    public Class<? extends Packet> getPacketFor(String packetId) throws BadPacketException {
        if (getPackets().containsKey(packetId)) return getPackets().get(packetId);
        else throw new BadPacketException(packetId);
    }

    public String getPacketIdFor(Packet packet) throws BadPacketException {
        Class<? extends Packet> packetClass = packet.getClass();
        if (getPackets().inverse().containsKey(packetClass))
            return getPackets().inverse().get(packetClass);
        else
            throw new BadPacketException(packetClass);
    }

    public boolean newPacket(String id, Class<? extends Packet> packet) {
        if (getPackets().containsKey(id) || getPackets().inverse().containsKey(packet))
            return false;
        getPackets().put(id, packet);
        return true;
    }

    public static boolean registerPacket(String id, Class<? extends Packet> packet) {
        return CalecheCore.get().getJedisFactory().getManager().newPacket(id, packet);
    }

}
