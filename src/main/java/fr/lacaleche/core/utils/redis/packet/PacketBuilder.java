package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketBuilder;

public class PacketBuilder implements IPacketBuilder {

    private StringBuilder builder;

    @Override
    public IPacketBuilder build(Object value) {
        if (builder == null) builder = new StringBuilder(value.toString());
        else builder.append(PacketData.DELIMITER).append(value);
        return this;
    }

    @Override
    public StringBuilder getStringBuilder() {
        return this.builder;
    }

    @Override
    public String toString() {
        return builder.toString();
    }
}
