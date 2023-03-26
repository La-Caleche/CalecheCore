package fr.lacaleche.core.utils.serializer.interfaces;

import fr.lacaleche.core.utils.serializer.SerializerAPI;

public interface CoreSerializer {
    
    public static CoreSerializer get() {
        return SerializerAPI.getInstance();
    }
    
    SerializerResult serialize(Object object);

    <T> T deserialize(String json, Class<T> clazz);
    
}
