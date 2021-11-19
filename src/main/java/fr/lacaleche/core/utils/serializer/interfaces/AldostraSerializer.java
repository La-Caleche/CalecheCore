package fr.lacaleche.core.utils.serializer.interfaces;

import fr.lacaleche.core.utils.serializer.SerializerAPI;

public interface AldostraSerializer {
    
    public static AldostraSerializer get() {
        return SerializerAPI.getInstance();
    }
    
    public IResult serialize(Object object);
    
}
