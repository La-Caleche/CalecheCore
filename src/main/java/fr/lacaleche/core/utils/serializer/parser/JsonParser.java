package fr.lacaleche.core.utils.serializer.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.BooleanNode;
import com.fasterxml.jackson.databind.node.IntNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;
import org.joor.Reflect;
import org.joor.ReflectException;

import java.util.ArrayList;
import java.util.HashMap;

public class JsonParser extends DefaultParser {
    
    public JsonParser(ISerializer serializer) {
        super(serializer);
    }
    
    @Override
    public Object parse(Object result, String field, JsonObject jsonObject) throws JsonProcessingException {
        if (result instanceof JsonObject element) {
            JsonObject jObj = null;
            if (jsonObject.has(field)) jObj = jsonObject.getAsJsonObject(field);
            else jObj = element;
            
            ObjectNode node      = new ObjectMapper().readValue(result.toString(), ObjectNode.class);
            String     fieldName = node.fieldNames().next();
            Object     value     = node.get(fieldName);
            
            parse(value, fieldName, jObj);
            
            jsonObject.add(field, jObj);
        } else {
            if (result instanceof Integer || result instanceof IntNode)
                jsonObject.addProperty(field, result instanceof Integer integer ? integer : ((IntNode) result).intValue());
            else if (result instanceof Boolean || result instanceof BooleanNode)
                jsonObject.addProperty(field, result instanceof Boolean bool ? bool : ((BooleanNode) result).booleanValue());
            else if (result instanceof ArrayList<?> arrayList) {
                JsonArray array = new JsonArray();
                arrayList.forEach(o -> {
                    JsonObject res = this.getSerializer().processObject(o);
                    if (res == null) array.add(o.toString());
                    else array.add(res);
                });
                jsonObject.add(field, array);
            } else if (result instanceof HashMap<?, ?> map) {
                Reflect r = Reflect.on(result);
                
                JsonObject obj = new JsonObject();
                map.forEach((o, o2) -> {
                    JsonObject valueRes = this.getSerializer().processObject(o2);
                    Reflect reflect  = Reflect.on(o);
                    String     key      = "";
                    
                    try {
                        key = reflect.get("name");
                    } catch (ReflectException ignored) {
                        key = "no_name_%s".formatted(o.getClass().getSimpleName());
                    }
    
                    try {
                        parse(valueRes == null ? o2 : valueRes, key, obj);
                    } catch (JsonProcessingException e) {
                        SentryAPIImpl.getInstance().captureException(e);
                    }
                });
                jsonObject.add(field, obj);
            } else if(result instanceof TextNode text)
                jsonObject.addProperty(field, text.asText());
            else if (result instanceof String string)
                jsonObject.addProperty(field, string);
            else jsonObject.addProperty(field, result.toString() + "-" + result.getClass());
        }
        
        return jsonObject;
    }
    
}
