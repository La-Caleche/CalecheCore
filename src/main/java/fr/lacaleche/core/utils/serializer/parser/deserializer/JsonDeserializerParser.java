package fr.lacaleche.core.utils.serializer.parser.deserializer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;
import fr.lacaleche.core.utils.Logger;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.serializer.interfaces.IDeserializer;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;
import org.joor.Reflect;
import org.joor.ReflectException;

import java.util.ArrayList;
import java.util.HashMap;

public class JsonDeserializerParser<T> extends AbstractDeserializerParser<T> {

    public JsonDeserializerParser(IDeserializer<T> deserializer) {
        super(deserializer);
    }

    @Override
    public void parse(T t, Reflect reflect, String field, JsonNode jsonNode) {
        if (jsonNode instanceof IntNode intNode)
            reflect.set(field, intNode.intValue());
        else if (jsonNode instanceof BooleanNode booleanNode)
            reflect.set(field, booleanNode.booleanValue());
        else if (jsonNode instanceof DoubleNode doubleNode)
            reflect.set(field, doubleNode.doubleValue());
        else if (jsonNode instanceof FloatNode floatNode)
            reflect.set(field, floatNode.floatValue());
        else if (jsonNode instanceof LongNode longNode)
            reflect.set(field, longNode.longValue());
        else if (jsonNode instanceof TextNode textNode)
            reflect.set(field, textNode.asText());
        else if (jsonNode instanceof NullNode nullNode)
            reflect.set(field, null);
        else if (jsonNode instanceof BinaryNode binaryNode)
            reflect.set(field, binaryNode.binaryValue());
        else if (jsonNode instanceof MissingNode missingNode)
            reflect.set(field, null);
        else if (jsonNode instanceof POJONode pojoNode)
            reflect.set(field, pojoNode.getPojo());
        else if (jsonNode instanceof ShortNode shortNode)
            reflect.set(field, shortNode.shortValue());
        else if (jsonNode instanceof BigIntegerNode bigIntegerNode)
            reflect.set(field, bigIntegerNode.bigIntegerValue());
        else if (jsonNode instanceof DecimalNode decimalNode)
            reflect.set(field, decimalNode.decimalValue());
        else if (jsonNode instanceof ValueNode valueNode)
            reflect.set(field, valueNode.asText());
        else reflect.set(field, jsonNode.asText());
    }
}
