package fr.lacaleche.core.utils.seripet.typesconverter.converters;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.typesconverter.interfaces.TypeConverter;

public class DoubleConverter implements TypeConverter<Double> {

    @Override
    public Double convert(JsonNode node) {
        return node.asDouble();
    }

    @Override
    public Double convert(String value) {
        return Double.parseDouble(value);
    }

}