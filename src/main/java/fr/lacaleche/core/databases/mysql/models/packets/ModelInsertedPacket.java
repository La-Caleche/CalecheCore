package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;

@Packet(name = "ModelInsertedPacket")
public class ModelInsertedPacket extends AbstractModelPacket {

    public ModelInsertedPacket() {
        super();
    }

    public ModelInsertedPacket(SqlModel resource) {
        super(resource);
    }

}
