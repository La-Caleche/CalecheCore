package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;
import org.joor.Reflect;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class MapStrategy extends AbstractStrategy<Map<?, ?>> {

    @Override
    public boolean supports(Class<?> clazz) {
        return Map.class.isAssignableFrom(clazz);
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        Map<?, ?> map = (Map<?, ?>) value;

        SeripetStrategyFactory factory = CoreSerializer.get().getFactory();
        SeripetStrategy<?> valueStrategy = factory.getStrategies().stream().filter(s -> s.supports(map.values().iterator().next().getClass())).findFirst().orElse(null);

        if (valueStrategy == null) {
            throw new RuntimeException("No strategy found for " + map.values().iterator().next().getClass().getName());
        }

        ObjectNode valuesNode = new ObjectMapper().createObjectNode();
        map.forEach((o, o2) -> {
            valueStrategy.serialize(o.toString(), o2, valuesNode);
        });

        ObjectNode obj = new ObjectMapper().createObjectNode();

        obj.put("keyType", map.keySet().iterator().next().getClass().getName());
        obj.put("valueType", map.values().iterator().next().getClass().getName());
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
    public Map<?, ?> deserialize(JsonNode jsonNode) {
        Map<Object, Object> map = new HashMap<>();

        try {
            Class<?> keyType = this.getStrategyFactory().getClass(jsonNode.get("keyType").asText());
            Class<?> valueType = this.getStrategyFactory().getClass(jsonNode.get("valueType").asText());

            TypeConverterFactory converterFactory = CoreSerializer.get().getTypeConverterFactory();

            JsonNode node = jsonNode.get("values");
            TypeConverter<?> keyConverter = converterFactory.getConverter(keyType);
            TypeConverter<?> valueConverter = converterFactory.getConverter(valueType);

            assert node != null;
            assert keyConverter != null;
            assert valueConverter != null;

            node.fieldNames().forEachRemaining(s -> map.put(keyConverter.convert(s), valueConverter.convert(node.get(s))));
        } catch (ClassNotFoundException exception) {
            Logger.customDebugWCheck("MapStrategy", "Their is no class for the map key or value : %s", exception.getMessage());
        }

        return map;
    }

}
