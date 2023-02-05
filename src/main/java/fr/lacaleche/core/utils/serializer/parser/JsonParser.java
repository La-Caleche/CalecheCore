package fr.lacaleche.core.utils.serializer.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.*;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;
import org.joor.Reflect;
import org.joor.ReflectException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

public class JsonParser extends DefaultParser {

    public JsonParser(ISerializer serializer) {
        super(serializer);
    }
    
    @Override
    public Object parse(Object result, String field, ObjectNode objectNode) {
        if (result instanceof ObjectNode element) {
            ObjectNode subObject = element;
            if (objectNode.has(field)) subObject = (ObjectNode) objectNode.get(field);

            JsonNode node      = null;
            try {
                node = new ObjectMapper().readValue(result.toString(), JsonNode.class);
            } catch (JsonProcessingException e) {
                SentryAPIImpl.getInstance().captureException(e);
                return null;
            }
            String     fieldName = node.fieldNames().next();
            Object     value     = node.get(fieldName);
            
            this.parse(value, fieldName, subObject);

            objectNode.set(field, subObject);
        } else {
            if (result instanceof Integer || result instanceof IntNode)
                objectNode.put(field, this.parseInt(result));
            else if (result instanceof Boolean || result instanceof BooleanNode)
                objectNode.put(field, this.parseBoolean(result));
            else if (result instanceof Double || result instanceof DoubleNode)
                objectNode.put(field, this.parseDouble(result));
            else if (result instanceof Float || result instanceof FloatNode)
                objectNode.put(field, this.parseFloat(result));
            else if (result instanceof Long || result instanceof LongNode)
                objectNode.put(field, this.parseLong(result));
            else if (result instanceof ArrayList<?> arrayList) {
                ArrayNode array = new ArrayNode(JsonNodeFactory.instance);
                arrayList.forEach(o -> {
                    JsonNode res = this.getSerializer().processObject(o);
                    if (res == null) array.add(o.toString());
                    else array.add(res);
                });
                objectNode.set(field, array);
            } else if (result instanceof HashMap<?, ?> map) {
                Reflect r = Reflect.on(result);

                ObjectNode obj = new ObjectMapper().createObjectNode();
                map.forEach((o, o2) -> {
                    JsonNode valueRes = this.getSerializer().processObject(o2);
                    Reflect reflect  = Reflect.on(o);
                    String     key      = "";
                    
                    try {
                        key = reflect.get("name");
                    } catch (ReflectException ignored) {
                        key = "no_name_%s".formatted(o.getClass().getSimpleName());
                    }
    
                    this.parse(valueRes == null ? o2 : valueRes, key, obj);
                });
                objectNode.set(field, obj);
            } else if(result instanceof TextNode text)
                objectNode.put(field, text.asText());
            else if (result instanceof String string)
                objectNode.put(field, string);
            else objectNode.put(field, result.toString() + "-" + result.getClass());
        }

        return objectNode;
    }

    private int parseInt(Object r) {
        if (r instanceof Integer integer) return integer;
        else if (r instanceof IntNode intNode) return intNode.intValue();
        else return 0;
    }

    private double parseDouble(Object r) {
        if (r instanceof Double d) return d;
        else if (r instanceof DoubleNode doubleNode) return doubleNode.doubleValue();
        else return 0d;
    }

    private float parseFloat(Object r) {
        if (r instanceof Float f) return f;
        else if (r instanceof FloatNode floatNode) return floatNode.floatValue();
        else return 0f;
    }

    private long parseLong(Object r) {
        if (r instanceof Long l) return l;
        else if (r instanceof IntNode intNode) return intNode.longValue();
        else return 0L;
    }

    private boolean parseBoolean(Object r) {
        if (r instanceof Boolean bool) return bool;
        else if (r instanceof BooleanNode boolNode) return boolNode.booleanValue();
        else return false;
    }
    
}
