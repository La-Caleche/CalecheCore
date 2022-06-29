package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.utils.Token;
import fr.lacaleche.core.utils.promises.interfaces.Reject;
import fr.lacaleche.core.utils.promises.interfaces.Resolve;
import fr.lacaleche.core.utils.redis.packet.enums.PacketType;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketBuilder;
import fr.lacaleche.core.utils.redis.packet.transaction.enums.TransactionResult;

public abstract class TransactionalPacket extends PacketImpl {

    private Token token;
    private Resolve<Object> resolve;
    private Reject<Object> reject;
    private PacketType packetType;
    private Object response;
    private TransactionResult result;

    @Override
    public IPacketBuilder buildDefault() {
        return super.buildDefault().build(this.getToken()).build(this.getPacketType());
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

    public <T> T getResponse() {
        return (T) response;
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
}
