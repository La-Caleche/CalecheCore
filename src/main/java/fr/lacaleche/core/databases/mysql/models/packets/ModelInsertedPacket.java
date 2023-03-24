package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

@Packet(name = "ModelInsertedPacket")
public class ModelInsertedPacket extends AbstractModelPacket {

    public ModelInsertedPacket() {
    }

    public ModelInsertedPacket(SqlModel resource) {
        super(resource);
    }

}
