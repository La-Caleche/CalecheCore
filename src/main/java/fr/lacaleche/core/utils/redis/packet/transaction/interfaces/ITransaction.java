package fr.lacaleche.core.utils.redis.packet.transaction.interfaces;

import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.Token;

public interface ITransaction {

    /**
     * TODO
     * */
    Token getToken();

    /**
     * TODO
     * */
    PacketImpl getPacket();

    /**
     * TODO
     * */
    void execute();

    /**
     * TODO
     * */
    void timedOut();

    /**
     * TODO
     * */
    Object result();

    /**
     * TODO
     * */
    void setResult(Object result);
}
