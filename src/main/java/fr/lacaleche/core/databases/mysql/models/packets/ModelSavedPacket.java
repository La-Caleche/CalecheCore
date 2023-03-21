package fr.lacaleche.core.databases.mysql.models.packets;

import fr.lacaleche.core.databases.generic.ModelFilter;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.models.interfaces.ISqlModel;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;

@Packet(name = "ModelSavedPacket")
public class ModelSavedPacket extends PacketImpl {

    private String resourceClass;
    private int resourceId;

    public ModelSavedPacket() {
    }

    public ModelSavedPacket(SqlModel resource) {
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

    public SqlModel buildResource() {
        if (!this.resourceAvailable()) return null;
        return new ModelFilter<SqlModel>().find(this.getResourceClassAsClass(), (model) -> model.getId() == this.getResourceId());
    }

    public Class<SqlModel> getResourceClassAsClass() {
        try {
            return (Class<SqlModel>) Class.forName(this.resourceClass);
        } catch (ClassNotFoundException exception) {
            SentryAPIImpl.getInstance().captureException(exception);
        }
        return null;
    }

    private boolean resourceAvailable() {
        try {
            Class<SqlModel> clazz = (Class<SqlModel>) Class.forName(this.resourceClass);
            return true;
        } catch (ClassNotFoundException exception) {
            return false;
        }
    }

    @Override
    public String write() {
        return buildDefault().build(this.getResourceClass()).build(this.getResourceId()).toString();
    }

}