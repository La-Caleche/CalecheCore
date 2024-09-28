package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;

@Serializer(variables = {"resourceClass", "resourceId"})
public abstract class AbstractModelPacket extends PacketImpl {

    private String resourceClass;
    private int resourceId;

    public AbstractModelPacket() {
        super();
    }

    public AbstractModelPacket(SqlModel resource) {
        super();
        this.resourceClass = resource.getClass().getName();
        this.resourceId = resource.getId();
    }

    public String getResourceClass() {
        return resourceClass;
    }

    public int getResourceId() {
        return resourceId;
    }

}
