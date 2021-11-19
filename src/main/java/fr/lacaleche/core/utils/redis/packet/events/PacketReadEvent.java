package fr.lacaleche.core.utils.redis.packet.events;

import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.utils.redis.packet.Packet;

public class PacketReadEvent extends CoreEvent {

    private Packet packet;

    public PacketReadEvent(Packet packet) {
        this.packet = packet;
    }

    public Packet getPacket() {
        return packet;
    }

}
