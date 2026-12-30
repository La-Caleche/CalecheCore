package fr.lacaleche.core.redis.protocol;

import fr.lacaleche.core.redis.packet.Packet;
import fr.lacaleche.core.redis.request.Request;
import fr.lacaleche.core.serial.SerialException;
import fr.lacaleche.core.serial.Serializer;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.Arrays;

/**
 * What a class of packets is.
 *
 * @param name   the packet's name
 * @param answer what its answer holds, null when it is not a {@link Request}
 */
public record PacketClass<P extends Record>(Class<P> type, String name, Type answer) {

    /** @throws SerialException when a server could not read such a packet, with what to write */
    public static <P extends Record> PacketClass<P> of(Class<P> type, Serializer serializer) {
        serializer.check(type);
        Packet packet = type.getAnnotation(Packet.class);
        if (packet == null) throw new SerialException("%s is not a packet: give it @Packet(\"its name\")".formatted(type.getName()));
        refuseTheNamesOfTheEnvelope(type);
        if (!Request.class.isAssignableFrom(type)) return new PacketClass<>(type, packet.value(), null);

        Type answer = answerOf(type);
        try {
            serializer.check(answer);
        } catch (SerialException exception) {
            throw new SerialException("The answer of %s: %s".formatted(type.getName(), exception.getMessage()), exception);
        }
        return new PacketClass<>(type, packet.value(), answer);
    }

    public boolean isRequest() {
        return this.answer != null;
    }

    /** The envelope is written over the packet's own fields: one with the same name would be lost without a word. */
    private static void refuseTheNamesOfTheEnvelope(Class<?> type) {
        for (RecordComponent component : type.getRecordComponents()) {
            String name = component.getName();
            if (PacketTexts.ENVELOPE.contains(name))
                throw new SerialException("%s.%s would be lost: every packet already says its own %s. Rename it, as in player%s"
                        .formatted(type.getName(), name, name, Character.toUpperCase(name.charAt(0)) + name.substring(1)));
        }
    }

    private static Type answerOf(Class<?> type) {
        return Arrays.stream(type.getGenericInterfaces())
                .filter(ParameterizedType.class::isInstance)
                .map(ParameterizedType.class::cast)
                .filter(generic -> generic.getRawType() == Request.class)
                .map(generic -> generic.getActualTypeArguments()[0])
                .findFirst()
                .orElseThrow(() -> new SerialException("%s does not say what its answer is: write implements Request<String>"
                        .formatted(type.getName())));
    }
}
