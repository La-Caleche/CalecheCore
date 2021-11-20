package fr.lacaleche.core.utils.redis.packet.transaction.interfaces;

import java.util.Map;

public interface ITransactionManager {

    /**
     * TODO
     *
     * @since 1.0.0
     * */
    public void registerTransaction(ITransaction transaction);

    /**
     * TODO
     * */
    public void callTransaction(ITransaction transaction);

    /**
     * TODO
     * */
    public Map<String, ITransaction> getTransactions();

}
