package fr.lacaleche.core.utils.redis.packet.transaction;

import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.promises.Promise;
import fr.lacaleche.core.utils.promises.interfaces.Reject;
import fr.lacaleche.core.utils.promises.interfaces.Resolve;
import fr.lacaleche.core.utils.redis.packet.PacketImpl;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransaction;

public class Transaction implements ITransaction {

    private final Token token;
    private final PacketImpl packet;
    private final Resolve<Object> resolve;
    private final Reject<Object> reject;
    private Object result = null;

    public Transaction(PacketImpl packet, Token token, Resolve<Object> resolve, Reject<Object> reject) {
        this.packet = packet;
        this.token = token;
        this.resolve = resolve;
        this.reject = reject;
    }

    @Override
    public void execute() {
        getPromise().then(resolve, reject);
    }

    @Override
    public PacketImpl getPacket() {
        return packet;
    }

    @Override
    public void timedOut() {
        Promise<Object> promise = new Promise<Object>() {
            @Override
            public void run() {
                this.reject(false);
            }
        };
        promise.then(resolve, reject);
    }

    private Promise<Object> getPromise() {
        ITransaction transaction = this;
        return new Promise<Object>() {
            @Override
            public void run() {
                if (token.equals(transaction.getToken())) {
                    if (transaction.result() != null) this.resolve(transaction.result());
                    else this.reject(false);
                }
            }
        };
    }

    @Override
    public Token getToken() {
        return this.token;
    }

    @Override
    public Object result() {
        return this.result;
    }

    @Override
    public void setResult(Object result) {
        this.result = result;
    }
}
