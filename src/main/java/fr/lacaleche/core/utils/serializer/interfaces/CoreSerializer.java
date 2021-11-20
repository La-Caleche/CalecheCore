package fr.lacaleche.core.utils.serializer.interfaces;

import fr.lacaleche.core.utils.serializer.SerializerAPI;

public interface CoreSerializer {
    
    public static CoreSerializer get() {
        return SerializerAPI.getInstance();
    }
    
    public IResult serialize(Object object);
    
}
