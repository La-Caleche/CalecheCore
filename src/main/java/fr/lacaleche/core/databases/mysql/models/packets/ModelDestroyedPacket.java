package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;

@Packet(name = "ModelDestroyedPacket")
public class ModelDestroyedPacket extends AbstractModelPacket {

    public ModelDestroyedPacket() {
        super();
    }

    public ModelDestroyedPacket(SqlModel resource) {
        super(resource);
    }

}
