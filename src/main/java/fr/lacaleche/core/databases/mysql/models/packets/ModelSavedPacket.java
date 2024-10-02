package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;

@Packet(name = "ModelSavedPacket")
public class ModelSavedPacket extends AbstractModelPacket {

    public ModelSavedPacket() {
        super();
    }

    public ModelSavedPacket(SqlModel resource) {
        super(resource);
    }

}
