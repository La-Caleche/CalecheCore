package fr.lacaleche.core.utils.redis.packet.transaction.interfaces;

import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.redis.packet.transaction.enums.TransactionResult;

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
    TransactionResult result();

    /**
     * TODO
     * */
    void setResult(TransactionResult result);

    /**
     * TODO
     * */
    Object response();

    /**
     * TODO
     * */
    void setResponse(Object response);
}
