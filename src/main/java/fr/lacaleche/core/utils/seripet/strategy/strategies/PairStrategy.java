package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.commons.pairs.Pair;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.None;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.DeserializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;
import org.joor.Reflect;

import java.util.List;
import java.util.UUID;

public class PairStrategy extends AbstractStrategy<ObjectNode, Pair<?, ?>> {

    @Override
    public boolean supports(Class<?> clazz) {
        return clazz.equals(Pair.class);
    }

    @Override
    public ObjectNode serialize(Object object) {
        Pair<?, ?> pair = (Pair<?, ?>) object;

        ObjectNode obj = new ObjectMapper().createObjectNode();
        obj.set("left", this.serializeSide(pair.getLeft()));
        obj.set("right", this.serializeSide(pair.getRight()));

        return obj;
    }

    private ObjectNode serializeSide(Object value) {
        SeripetStrategyFactory factory = CoreSerializer.get().getFactory();

        Class<?> valueType = this.getValueType(value);
        SeripetStrategy<? extends BaseJsonNode, ?> valueStrategy = factory.getStrategies().stream().filter(s -> s.supports(valueType)).findFirst().orElse(null);

        ObjectNode obj = new ObjectMapper().createObjectNode();
        if (valueStrategy == null)
            throw new RuntimeException("No strategy found for " + valueType.getName());

        obj.set("value", valueStrategy.serialize(value));
        obj.put("__class", valueType.getName());
        obj.put("__strategy", valueStrategy.getClass().getName());

        return obj;
    }

    private Object deserializeSide(JsonNode jsonNode) {
        Seripet.debug(Source.at("PairStrategy:deserializeSide"), "Deserializing side: %s", jsonNode.toString());

        SeripetStrategyFactory factory = CoreSerializer.get().getFactory();
        SeripetStrategy<? extends BaseJsonNode, ?> strategy = factory.getStrategies().stream()
                .filter(seripetStrategy -> seripetStrategy.getClass().getName().equals(jsonNode.get("__strategy").asText())).findFirst()
                .orElse(factory.getDefaultStrategy());

        if (strategy == null)
            throw new RuntimeException("No strategy found for " + jsonNode.get("__strategy").asText());

        Seripet.debug(Source.at("PairStrategy:deserializeSide"), "Deserializing value: %s with strategy %s", jsonNode.get("value").toString(), strategy.getClass().getName());

        return strategy.deserialize(jsonNode.get("value"));
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        SerializedResult result = CoreSerializer.get().serialize(value);
        if (result.failed()) return;
        node.add(result.getJsonNode());
    }

    @Override
    public Pair<?, ?> deserialize(JsonNode jsonNode) {
        return new Pair<>(this.deserializeSide(jsonNode.get("left")), this.deserializeSide(jsonNode.get("right")));
    }

    private Class<?> getValueType(Object object) {
        List<Serializer> serializers = this.getSerializers(object.getClass());
        if (serializers.isEmpty()) return object.getClass();

        Serializer serializer = serializers.stream().filter(s -> s.as() != None.class).findFirst().orElse(null);
        return serializer == null ? object.getClass() : serializer.as();
    }

}
