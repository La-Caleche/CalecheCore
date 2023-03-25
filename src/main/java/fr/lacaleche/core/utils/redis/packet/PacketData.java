package fr.lacaleche.core.utils.redis.packet;

import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.redis.packet.interfaces.IPacketData;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class PacketData implements IPacketData {

    public static final String DELIMITER = "∔";

    private String rawData;
    private List<String> data;

    private int index;

    public PacketData(String rawData) {
        this.rawData = rawData;
        this.data = Arrays.stream(rawData.split(DELIMITER)).toList();
        this.index = 3;
    }

    @Override
    public String id() {
        return this.data.get(0);
    }

    @Override
    public UUID UUID() {
        return UUID.fromString(this.data.get(1));
    }

    @Override
    public String from() {
        return this.data.get(2);
    }

    @Override
    public <T> T next() {
        return (T) this.data.get(this.index++);
    }

    @Override
    public boolean hasNext() {
        return this.data.size() > this.index;
    }

    @Override
    public String raw() {
        return this.rawData;
    }

}
