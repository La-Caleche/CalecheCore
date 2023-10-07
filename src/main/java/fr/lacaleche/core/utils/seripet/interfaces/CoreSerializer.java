package fr.lacaleche.core.utils.seripet.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;

public interface CoreSerializer {
    
    public static CoreSerializer get() {
        return Seripet.getInstance();
    }
    
    SerializedResult serialize(Object object);

    <T> DeserializedResult<T> deserialize(String json, Class<T> clazz);

    JsonNode toJson(String json);

    SeripetStrategyFactory getFactory();

    TypeConverterFactory getTypeConverterFactory();
    
}
