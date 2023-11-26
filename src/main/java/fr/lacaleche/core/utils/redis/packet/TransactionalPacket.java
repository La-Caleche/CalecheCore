package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.promises.interfaces.Reject;
import fr.lacaleche.core.utils.promises.interfaces.Resolve;
import fr.lacaleche.core.utils.redis.packet.enums.PacketType;
import fr.lacaleche.core.utils.redis.packet.transaction.Transaction;
import fr.lacaleche.core.utils.redis.packet.transaction.enums.TransactionResult;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;

import java.util.ArrayList;
import java.util.List;

@Serializer(variables = {"token", "packetType", "response", "result"})
public abstract class TransactionalPacket extends PacketImpl {

    private Token token;
    private Resolve<Object> resolve;
    private Reject<Object> reject;
    private PacketType packetType;
    private Object response;
    private TransactionResult result;

    public TransactionalPacket() {
        super();
        this.result = TransactionResult.PENDING;
    }

    public Token getToken() {
        return token;
    }

    public Resolve<Object> getResolve() {
        return resolve;
    }

    public Reject<Object> getReject() {
        return reject;
    }

    public PacketType getPacketType() {
        return packetType;
    }

    public Object getResponse() {
        return response;
    }

    public <T> T getResponseAs(Class<T> clazz) {
        return clazz.cast(response);
    }

    public <T> List<T> getResponseAsList(Class<T> clazz) {
        if (!(response instanceof List<?> list)) return List.of();

        List<T> newList = new ArrayList<>();
        for (Object object : list)
            newList.add(clazz.cast(object));
        return newList;
    }

    public TransactionResult getResult() {
        return result;
    }

    public void setToken(Token token) {
        this.token = token;
    }

    public void setResolve(Resolve<Object> resolve) {
        this.resolve = resolve;
    }

    public void setReject(Reject<Object> reject) {
        this.reject = reject;
    }

    public void setPacketType(PacketType packetType) {
        this.packetType = packetType;
    }

    public void setResponse(Object response) {
        this.response = response;
    }

    public void setResult(TransactionResult result) {
        this.result = result;
    }

    @Override
    public String write() {
        if (getPacketType() == PacketType.REQUEST) {
            Core.get().getTransactionManager().registerTransaction(new Transaction(this, this.getToken(), this.getResolve(), this.getReject()));
        }
        return super.write();
    }
}
