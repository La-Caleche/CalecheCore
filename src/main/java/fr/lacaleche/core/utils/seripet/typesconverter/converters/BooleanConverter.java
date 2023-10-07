package fr.lacaleche.core.utils.seripet.typesconverter.converters;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;

public class BooleanConverter implements TypeConverter<Boolean> {

    @Override
    public Boolean convert(JsonNode node) {
        return node.asBoolean();
    }

    @Override
    public Boolean convert(String value) {
        return Boolean.parseBoolean(value);
    }

}