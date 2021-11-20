package fr.lacaleche.core.utils.serializer;

import fr.lacaleche.core.utils.serializer.impl.SerializerImpl;
import fr.lacaleche.core.utils.serializer.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.serializer.interfaces.IResult;

public class SerializerAPI implements CoreSerializer {
    
    private static CoreSerializer instance;
    
    public SerializerAPI() {
        instance = this;
    }
    
    public static CoreSerializer getInstance() {
        if (instance == null) return new SerializerAPI();
        return instance;
    }
    
    @Override
    public IResult serialize(Object object) {
        return new SerializerImpl(object).serialize();
    }
    
}
