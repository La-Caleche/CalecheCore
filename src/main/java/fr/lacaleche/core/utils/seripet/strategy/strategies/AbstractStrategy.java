package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.lang.reflect.Field;

public abstract class AbstractStrategy<T> implements SeripetStrategy<T> {

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {}

    @Override
    public T deserialize(JsonNode jsonNode) { return null; }

}
