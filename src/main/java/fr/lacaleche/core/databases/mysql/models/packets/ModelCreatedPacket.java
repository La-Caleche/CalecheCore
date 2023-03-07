package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.generic.interfaces.Model;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

import java.util.UUID;

@Packet(name = "ModelCreatedPacket")
public class ModelCreatedPacket extends PacketImpl {

    private String resourceClass;
    private int resourceId;

    public ModelCreatedPacket() {
    }
    public ModelCreatedPacket(SqlModel resource) {
        this.resourceClass = resource.getClass().getName();
        this.resourceId = resource.getId();
    }

    @Override
    public void read(IPacketData data) {
        this.resourceClass = data.next();
        this.resourceId = Integer.parseInt(data.next());
    }

    public String getResourceClass() {
        return resourceClass;
    }

    public int getResourceId() {
        return resourceId;
    }

    public Class<? extends SqlModel> getResourceClassAsClass() {
        try {
            return (Class<? extends SqlModel>) Class.forName(this.resourceClass);
        } catch (ClassNotFoundException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
        }
        return null;
    }

    @Override
    public String write() {
        return buildDefault().build(this.getResourceClass()).build(this.getResourceId()).toString();
    }

}
