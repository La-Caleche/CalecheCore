package fr.lacaleche.core.utils.seripet.typesconverter.interfaces;

import com.fasterxml.jackson.databind.JsonNode;

public interface TypeConverter<T> {

    T convert(JsonNode node);

    T convert(String value);

}
