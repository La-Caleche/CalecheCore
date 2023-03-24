package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

@Packet(name = "ModelSavedPacket")
public class ModelSavedPacket extends AbstractModelPacket {

    public ModelSavedPacket() {
    }

    public ModelSavedPacket(SqlModel resource) {
        super(resource);
    }

}