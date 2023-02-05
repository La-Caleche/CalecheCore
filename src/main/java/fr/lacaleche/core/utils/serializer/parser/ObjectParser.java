package fr.lacaleche.core.utils.serializer.parser;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;
import org.joor.Reflect;
import org.joor.ReflectException;

public class ObjectParser extends DefaultParser {
    
    public ObjectParser(ISerializer serializer) {
        super(serializer);
    }
    
    @Override
    public Object parse(String[] fields, Object object, int index) {
        ObjectNode objectNode = new ObjectMapper().createObjectNode();
        Reflect reflect    = Reflect.on(object);
        
        if (fields.length == 1 || index + 1 == fields.length) {
            String field = fields[index];

            try {
                Object o = fieldExists(reflect, field) ? reflect.get(field) : reflect.call(field);
                Object tmp = null;
                if ((tmp = this.getSerializer().processObject(o)) != null) return tmp;
                else {
                    if (o instanceof Reflect reflected)
                        o = reflected.get();
                    return o;
                }
            } catch (ReflectException exception) {
                return "null";
            }
        } else {
            String field  = fields[index];
            Object result = parse(fields, reflect.get(field), index + 1);
            this.getSerializer().getJsonParser().parse(result, fields[index + 1], objectNode);
        }
        return objectNode;
    }
    
    private boolean fieldExists(Reflect reflect, String field) {
        try {
            return reflect.get(field) != null;
        } catch (ReflectException exception) {
            return false;
        }
    }
    
}
