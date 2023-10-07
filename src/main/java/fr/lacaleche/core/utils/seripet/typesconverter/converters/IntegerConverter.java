package fr.lacaleche.core.utils.seripet.typesconverter.converters;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;

public class IntegerConverter implements TypeConverter<Integer> {

    @Override
    public Integer convert(JsonNode node) {
        return node.asInt();
    }

    @Override
    public Integer convert(String value) {
        return Integer.parseInt(value);
    }

}