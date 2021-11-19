package fr.lacaleche.core.utils.transaction.interfaces;

import java.util.Map;

public interface ITransactionManager {

    /**
     * TODO
     *
     * @since 2.0.0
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
