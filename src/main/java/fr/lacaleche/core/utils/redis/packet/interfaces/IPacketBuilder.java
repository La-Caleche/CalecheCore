package fr.lacaleche.core.utils.redis.packet.interfaces;

public interface IPacketBuilder {

    /**
     * TODO
     * */
    IPacketBuilder build(Object value);

    /**
     * TODO
     * */
    StringBuilder getStringBuilder();

}
