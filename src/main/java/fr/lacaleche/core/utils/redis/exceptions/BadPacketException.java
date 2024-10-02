package fr.lacaleche.core.utils.redis.exceptions;

import fr.lacaleche.core.utils.redis.packet.interfaces.IPacket;

import java.io.IOException;
import java.io.Serial;
import java.util.Locale;

public class BadPacketException extends IOException {

    @Serial
    private static final long serialVersionUID = 1245728137153977853L;

    public BadPacketException(int packetId) {
        super("No packet for id " + packetId + " (0x" + Integer.toHexString(packetId).toUpperCase(Locale.ROOT) + ")");
    }

    public BadPacketException(Class<? extends IPacket> clazz) {
        super("No packet id for class " + clazz.getName());
    }

    public BadPacketException(String s) {
        super(s);
    }
}
