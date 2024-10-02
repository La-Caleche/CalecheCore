package fr.lacaleche.core.utils.redis.packet.transaction;

import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransaction;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;

import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

public class TransactionManager implements ITransactionManager {

    private final Map<String, ITransaction> transactions;
    private final Map<String, Timer> timers;

    public TransactionManager() {
        this.transactions = new HashMap<>();
        this.timers = new HashMap<>();
    }

    @Override
    public void registerTransaction(ITransaction transaction) {
        if (transaction == null || transactions.containsKey(transaction.getToken().toString())) return;
        transactions.put(transaction.getToken().toString(), transaction);
        Timer timer = new Timer();
        TimerTask task = new TimerTask() {
            @Override
            public void run() {
                transaction.timedOut();
                transactions.remove(transaction.getToken().toString());
                timers.remove(transaction.getToken().toString()).cancel();
            }
        };
        timers.put(transaction.getToken().toString(), timer);
        timer.schedule(task, 10 * 1000);
    }

    @Override
    public void callTransaction(ITransaction transaction) {
        if (!transactions.containsKey(transaction.getToken().toString())) return;
        transactions.get(transaction.getToken().toString()).execute();
        transactions.remove(transaction.getToken().toString());
        timers.remove(transaction.getToken().toString()).cancel();
    }

    @Override
    public Map<String, ITransaction> getTransactions() {
        return transactions;
    }
}
