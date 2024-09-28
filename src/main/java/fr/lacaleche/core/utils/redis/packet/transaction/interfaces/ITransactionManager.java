package fr.lacaleche.core.utils.redis.packet.transaction.interfaces;

import java.util.Map;

public interface ITransactionManager {

    /**
     * TODO
     *
     * @since 1.0.0
     * */
    void registerTransaction(ITransaction transaction);

    /**
     * TODO
     * */
    void callTransaction(ITransaction transaction);

    /**
     * TODO
     * */
    Map<String, ITransaction> getTransactions();

}
