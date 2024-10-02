package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.redis.packet.annotations.Packet;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacket;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;

import java.util.UUID;

@Serializer(variables = {"id", "uuid", "from"})
public abstract class PacketImpl implements IPacket {

    private final UUID uuid;
    private String from;

    public PacketImpl() {
        this.uuid = UUID.randomUUID();
        this.from = Core.get().conf().getHost();
    }

    @Override
    public String id() {
        if (this.getClass().isAnnotationPresent(Packet.class)) {
            return this.getClass().getAnnotation(Packet.class).name();
        } else throw new RuntimeException("Packet not annotated");
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }

    @Override
    public void setFrom(String from) {
        this.from = from;
    }

    @Override
    public String getFrom() {
        return from;
    }

    @Override
    public String write() {
        SerializedResult result = CoreSerializer.get().serialize(this);
        if (result.failed()) {
            SentryAPIImpl.getInstance().captureException(result.getException());
            return "";
        }
        return result.get();
    }

}
