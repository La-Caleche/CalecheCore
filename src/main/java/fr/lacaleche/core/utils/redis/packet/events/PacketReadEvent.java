package fr.lacaleche.core.utils.redis.packet.events;

import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;

public class PacketReadEvent extends CoreEvent {

    private PacketImpl packet;

    public PacketReadEvent(PacketImpl packet) {
        this.packet = packet;
    }

    public PacketImpl getPacket() {
        return packet;
    }

}
