package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

public abstract class AbstractModelPacket extends PacketImpl {

    private String resourceClass;
    private int resourceId;

    public AbstractModelPacket() {
    }

    public AbstractModelPacket(SqlModel resource) {
        this.resourceClass = resource.getClass().getName();
        this.resourceId = resource.getId();
    }

    @Override
    public void read(IPacketData data) {
        this.resourceClass = data.next();
        this.resourceId = Integer.parseInt(data.next());
    }

    @Override
    public String write() {
        return buildDefault().build(this.getResourceClass()).build(this.getResourceId()).toString();
    }

    public String getResourceClass() {
        return resourceClass;
    }

    public int getResourceId() {
        return resourceId;
    }

}
