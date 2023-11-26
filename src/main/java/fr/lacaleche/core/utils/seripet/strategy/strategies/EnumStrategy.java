package fr.lacaleche.core.utils.seripet.strategy.strategies;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import fr.lacaleche.core.utils.seripet.typesconverter.TypeConverterFactory;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;
import org.joor.Reflect;

import java.util.Map;

public class EnumStrategy extends AbstractStrategy<Map<?, ?>> {

    @Override
    public boolean supports(Class<?> clazz) {
        return Enum.class.isAssignableFrom(clazz);
    }

    @Override
    public void serialize(String field, Object value, ObjectNode node) {
        node.put(field, ((Enum<?>) value).name());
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
            Logger.customDebugWCheck("Enum %s does not have a value named %s", reflect.field(fieldName).type().getSimpleName(), jsonNode.asText());
            reflect.set(fieldName, null);
        }

    }

}
