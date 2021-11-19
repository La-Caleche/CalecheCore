package fr.lacaleche.core.utils.serializer;

import fr.lacaleche.core.utils.serializer.impl.SerializerImpl;
import fr.lacaleche.core.utils.serializer.interfaces.AldostraSerializer;
import fr.lacaleche.core.utils.serializer.interfaces.IResult;

public class SerializerAPI implements AldostraSerializer {
    
    private static AldostraSerializer instance;
    
    public SerializerAPI() {
        instance = this;
    }
    
    public static AldostraSerializer getInstance() {
        if (instance == null) return new SerializerAPI();
        return instance;
    }
    
    @Override
    public IResult serialize(Object object) {
        return new SerializerImpl(object).serialize();
    }
    
}
