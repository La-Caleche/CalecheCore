package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.TextNode;
import fr.lacaleche.core.utils.logger.Source;
import fr.lacaleche.core.utils.seripet.Seripet;
import org.joor.Reflect;

public class EnumStrategy extends AbstractStrategy<TextNode, Enum<?>> {

    @Override
    public boolean supports(Class<?> clazz) {
        return Enum.class.isAssignableFrom(clazz);
    }

    @Override
    public boolean canBeDeserialized(JsonNode jsonNode) {
        return jsonNode.isTextual();
    }

    @Override
    public TextNode serialize(Object value) {
        return new TextNode(((Enum<?>) value).name());
    }

    @Override
    public void insert(Object value, ArrayNode node) {
        node.add(((Enum<?>) value).name());
    }

    @Override
    public void deserialize(Reflect reflect, String fieldName, JsonNode jsonNode) {
        try {
            reflect.set(fieldName, Enum.valueOf((Class<? extends Enum>) reflect.field(fieldName).type(), jsonNode.asText()));
        } catch (IllegalArgumentException exception) {
            Seripet.debug(Source.at("EnumStrategy"), "Enum %s does not have a value named %s", reflect.field(fieldName).type().getSimpleName(), jsonNode.asText());
            reflect.set(fieldName, null);
        }
    }

    @Override
    public Enum<?> deserialize(JsonNode jsonNode) {
        return null;
    }

}
