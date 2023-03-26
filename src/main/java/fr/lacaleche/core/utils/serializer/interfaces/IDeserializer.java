package fr.lacaleche.core.utils.serializer.interfaces;

import com.fasterxml.jackson.databind.JsonNode;

public interface IDeserializer<T> {

    JsonNode getJsonNode();

    T deserialize();

}
