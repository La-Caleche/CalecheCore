package fr.lacaleche.core.utils.seripet.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;

public interface IDeserializer {

    <T> DeserializedResult<T> deserialize(JsonNode jsonNode, Class<T> clazz) throws DeserializationException;

    <T> T processNode(JsonNode jsonNode, Class<T> clazz);

}
