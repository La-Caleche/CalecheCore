package fr.lacaleche.core.utils.redis.packet.events;

import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.events.interfaces.Cancellable;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;

public class PacketWriteEvent extends CoreEvent implements Cancellable {

    private boolean cancelled = false;
    private PacketImpl packet;

    public PacketWriteEvent(PacketImpl packet) {
        this.packet = packet;
    }

    public PacketImpl getPacket() {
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
