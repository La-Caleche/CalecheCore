package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class AbstractStrategy<S extends BaseJsonNode, T> implements SeripetStrategy<S, T> {

    @Override
    public void serialize(String field, Object value, ObjectNode node) {}

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {}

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

    protected Class<?> getClazz(JsonNode jsonNode) {
        try {
            if (!jsonNode.has("__class")) return null;
            return this.getStrategyFactory().getClass(jsonNode.get("__class").asText());
        } catch (ClassNotFoundException exception) {
            Seripet.debug(Source.at("DefaultStrategy"), "Unable to find class %s for %s", jsonNode.get("__class").asText(), jsonNode.toString());
        }
        return null;
    }

}
