package fr.lacaleche.core.utils.serializer.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.serializer.annotations.Serializer;
import fr.lacaleche.core.utils.serializer.interfaces.SerializerParser;
import fr.lacaleche.core.utils.serializer.interfaces.SerializerResult;
import fr.lacaleche.core.utils.serializer.interfaces.ISerializer;
import fr.lacaleche.core.utils.serializer.parser.serializer.JsonSerializerParser;
import fr.lacaleche.core.utils.serializer.parser.serializer.ObjectSerializerParser;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class SerializerImpl implements ISerializer {

    private final Object objectToSerialize;
    private final SerializerParser jsonParser;
    private final SerializerParser objectParser;

    public SerializerImpl(Object objectToSerialize) {
        this.objectToSerialize = objectToSerialize;
        this.jsonParser = new JsonSerializerParser(this);
        this.objectParser = new ObjectSerializerParser(this);
    }

    @Override
    public SerializerResult serialize() {
        return new ResultImpl(this.processObject(this.getObject()));
    }

    @Override
    public Object getObject() {
        return this.objectToSerialize;
    }

    @Override
    public SerializerParser getJsonParser() {
        return this.jsonParser;
    }

    @Override
    public SerializerParser getObjectParser() {
        return this.objectParser;
    }

    @Override
    public JsonNode processObject(Object object) {
        final ObjectMapper mapper = new ObjectMapper();

        List<Serializer> serializers = this.getSerializers(object.getClass());
        if (serializers.isEmpty()) return null;

        ObjectNode objectNode = mapper.createObjectNode();
        List<String> vars = serializers.stream()
                .flatMap(anno -> Arrays.stream(anno.variables()))
                .toList();
        String formattedJson = "";

        vars.forEach(var -> {
            String[] subVarsSplitted = var.split("\\.");
            String currentVar = subVarsSplitted[0];
            Object result = this.getObjectParser().parse(subVarsSplitted, object, 0);

            this.getJsonParser().parse(result, currentVar, objectNode);
        });

        return objectNode;
    }

    private List<Serializer> getSerializers(Class<?> clazz) {
        List<Serializer> serializers = new ArrayList<>();
        while (clazz != null && clazz != Object.class) {
            Serializer[] currentAnnotations = clazz.getAnnotationsByType(Serializer.class);
            serializers.addAll(Arrays.asList(currentAnnotations));
            clazz = clazz.getSuperclass();
        }
        return serializers;
    }

}
