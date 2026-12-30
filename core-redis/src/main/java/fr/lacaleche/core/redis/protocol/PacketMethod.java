package fr.lacaleche.core.redis.protocol;

import fr.lacaleche.core.listener.ListenerMethod;
import fr.lacaleche.core.redis.packet.PacketReader;
import fr.lacaleche.core.redis.packet.Received;
import fr.lacaleche.core.redis.request.Asked;
import fr.lacaleche.core.redis.request.Request;
import fr.lacaleche.core.serial.SerialException;
import fr.lacaleche.core.serial.Serializer;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Optional;

/** A method with {@link PacketReader}, and the packet it reads. */
public record PacketMethod(ListenerMethod<PacketReader> method, Class<? extends Record> packet) {

    /** @return nothing when the method cannot read any packet, and then it was refused */
    public static Optional<PacketMethod> of(ListenerMethod<PacketReader> method, Serializer serializer) {
        Optional<Class<? extends Record>> packet = packetIn(method.parameter());
        if (packet.isEmpty()) {
            method.refuse("it takes a %s, which names no packet".formatted(method.parameter().getTypeName()),
                    "Take a Received<ThePacket>, or an Asked<TheAnswer, ThePacket> when the packet waits for an answer");
            return Optional.empty();
        }

        try {
            PacketClass.of(packet.get(), serializer);
        } catch (SerialException exception) {
            method.refuse("its packet cannot be read", exception.getMessage());
            return Optional.empty();
        }
        PacketMethod read = new PacketMethod(method, packet.get());
        if (read.answers() || !Request.class.isAssignableFrom(packet.get())) return Optional.of(read);

        method.refuse("%s waits for an answer".formatted(packet.get().getSimpleName()),
                "Take an Asked<TheAnswer, %s>".formatted(packet.get().getSimpleName()));
        return Optional.empty();
    }

    /** Whether the method takes a request, to answer it. */
    public boolean answers() {
        return this.method.parameter() instanceof ParameterizedType type && type.getRawType() == Asked.class;
    }

    private static Optional<Class<? extends Record>> packetIn(Type parameter) {
        if (!(parameter instanceof ParameterizedType type)) return Optional.empty();
        if (type.getRawType() != Received.class && type.getRawType() != Asked.class) return Optional.empty();

        // The packet is the last one in both.
        Type last = type.getActualTypeArguments()[type.getActualTypeArguments().length - 1];
        return last instanceof Class<?> packet ? Optional.of(packet.asSubclass(Record.class)) : Optional.empty();
    }
}
