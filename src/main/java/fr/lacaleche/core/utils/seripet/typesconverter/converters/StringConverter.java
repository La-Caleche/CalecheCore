package fr.lacaleche.core.utils.seripet.typesconverter.converters;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;

public class StringConverter implements TypeConverter<String> {

    @Override
    public String convert(JsonNode node) {
        return node.asText();
    }

    @Override
    public String convert(String value) {
        return value;
    }

}