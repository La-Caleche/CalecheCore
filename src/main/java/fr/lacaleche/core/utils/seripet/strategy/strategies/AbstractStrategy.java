package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class AbstractStrategy<T> implements SeripetStrategy<T> {

    @Override
    public void serialize(String field, Object value, ObjectNode node) {}

    @Override
    public ObjectNode serialize(Object value) { return null; }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {}

    @Override
    public T deserialize(JsonNode jsonNode) { return null; }

    protected SeripetStrategyFactory getStrategyFactory() {
        return CoreSerializer.get().getFactory();
    }

    protected List<Serializer> getSerializers(Class<?> clazz) {
        List<Serializer> serializers = new ArrayList<>();
        while (clazz != null && clazz != Object.class) {
            Serializer[] currentAnnotations = clazz.getAnnotationsByType(Serializer.class);
            serializers.addAll(Arrays.asList(currentAnnotations));
            clazz = clazz.getSuperclass();
        }
        return serializers;
    }

}
