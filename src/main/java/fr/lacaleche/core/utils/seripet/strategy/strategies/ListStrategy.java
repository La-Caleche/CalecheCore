package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.None;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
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

        Object first = list.iterator().next();
        Class<?> valueType = this.getValueType(first);
        ArrayNode valuesNode = new ObjectMapper().createArrayNode();
        SeripetStrategy<?> valueStrategy = factory.getStrategies().stream().filter(s -> s.supports(valueType)).findFirst().orElse(null);

        list.forEach((o) -> {
            if (valueStrategy == null) {
                SerializedResult result = CoreSerializer.get().serialize(o);
                if (result.succeeded())
                    valuesNode.add(result.getJsonNode());
            } else {
                valueStrategy.insert(o, valuesNode);
            }
        });

        ObjectNode obj = new ObjectMapper().createObjectNode();
        obj.put("__strategy", this.getClass().getName());
        obj.put("__class", valueType.getName());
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
        TypeConverterFactory converterFactory = CoreSerializer.get().getTypeConverterFactory();
        List<Object> list = new ArrayList<>();

        try {
            Class<?> valueType = this.getStrategyFactory().getClass(jsonNode.get("__class").asText());
            TypeConverter<?> valueConverter = converterFactory.getConverter(valueType);
            ArrayNode values = jsonNode.get("values").isArray() ? (ArrayNode) jsonNode.get("values") : null;
            if (values == null) return list;

            values.forEach(value -> {
                if (valueConverter == null) {
                    DeserializedResult result = CoreSerializer.get().deserialize(value.toString());
                    if (result.succeeded())
                        list.add(result.get());
                } else {
                    list.add(valueConverter.convert(value));
                }
            });
        } catch (ClassNotFoundException exception) {
            Logger.customDebugWCheck("Their is no class for the map key or value: %s", exception.getMessage());
        }

        return list;
    }

    private Class<?> getValueType(Object object) {
        List<Serializer> serializers = this.getSerializers(object.getClass());
        if (serializers.isEmpty()) return object.getClass();

        Serializer serializer = serializers.stream().filter(s -> s.as() != None.class).findFirst().orElse(null);
        return serializer == null ? object.getClass() : serializer.as();
    }

}
