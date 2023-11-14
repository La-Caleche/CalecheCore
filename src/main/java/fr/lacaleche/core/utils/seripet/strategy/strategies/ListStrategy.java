package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;
import org.joor.Reflect;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ListStrategy extends AbstractStrategy<List<?>> {

    @Override
    public boolean supports(Class<?> clazz) {
        return List.class.isAssignableFrom(clazz);
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        List<?> list = (List<?>) value;

        SeripetStrategyFactory factory = CoreSerializer.get().getFactory();
        if (list.isEmpty()) {
            ObjectNode obj = new ObjectMapper().createObjectNode();
            obj.put("valueType", "null");
            obj.set("values", new ObjectMapper().createArrayNode());
            node.set(field, obj);
            return;
        }

        Class<?> valueType = list.iterator().next().getClass();
        SeripetStrategy<?> valueStrategy = factory.getStrategies().stream().filter(s -> s.supports(valueType)).findFirst().orElse(null);

        if (valueStrategy == null) {
            throw new RuntimeException("No strategy found for " + valueType.getName());
        }

        ArrayNode valuesNode = new ObjectMapper().createArrayNode();
        list.forEach((o) -> valueStrategy.insert(o, valuesNode));

        ObjectNode obj = new ObjectMapper().createObjectNode();
        obj.put("valueType", valueType.getName());
        obj.set("values", valuesNode);
        node.set(field, obj);
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        SerializedResult result = CoreSerializer.get().serialize(value);
        if (result.failed()) return;
        node.add(result.getJsonNode());
    }

    @Override
    public List<?> deserialize(JsonNode jsonNode) {
        List<Object> list = new ArrayList<>();
        try {
            Class<?> valueType = Class.forName(jsonNode.get("valueType").asText());

            TypeConverterFactory converterFactory = CoreSerializer.get().getTypeConverterFactory();

            ArrayNode values = jsonNode.get("values").isArray() ? (ArrayNode) jsonNode.get("values") : null;
            TypeConverter<?> valueConverter = converterFactory.getConverter(valueType);

            assert values != null;
            assert valueConverter != null;

            values.forEach(value -> list.add(valueConverter.convert(value)));
        } catch (ClassNotFoundException exception) {
            Logger.customDebugWCheck("ListStrategy", "Their is no class for the map key or value : %s", exception.getMessage());
        }

        return list;
    }

}
