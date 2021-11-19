package fr.lacaleche.core.utils.redis.packet.events;

import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.events.interfaces.Cancellable;
import fr.lacaleche.core.utils.redis.packet.Packet;

public class PacketWriteEvent extends CoreEvent implements Cancellable {

    private boolean cancelled = false;
    private Packet packet;

    public PacketWriteEvent(Packet packet) {
        this.packet = packet;
    }

    public Packet getPacket() {
        return packet;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean b) {
        this.cancelled = b;
    }

}
