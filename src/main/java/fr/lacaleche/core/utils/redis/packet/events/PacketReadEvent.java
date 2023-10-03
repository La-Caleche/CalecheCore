package fr.lacaleche.core.utils.redis.packet.events;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.events.CoreEvent;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;

public class PacketReadEvent extends CoreEvent {

    private PacketImpl packet;
    private JsonNode data;

    public PacketReadEvent(PacketImpl packet, JsonNode data) {
        this.packet = packet;
        this.data = data;
    }

    public PacketImpl getPacket() {
        return packet;
    }

    public String from() {
        return data.get("from").asText();
    }

}
