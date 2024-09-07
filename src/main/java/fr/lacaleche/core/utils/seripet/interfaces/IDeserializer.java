package fr.lacaleche.core.utils.seripet.interfaces;

import com.fasterxml.jackson.databind.JsonNode;
import fr.lacaleche.core.utils.seripet.exceptions.DeserializationException;
import fr.lacaleche.core.utils.seripet.impl.DeserializedResultImpl;

public interface IDeserializer {

    <T> DeserializedResult<T> deserialize(JsonNode jsonNode) throws DeserializationException;

    DeserializedResultImpl<Class<?>> deserializeClass(JsonNode jsonNode) throws DeserializationException;

    <T> T processNode(JsonNode jsonNode);

}
