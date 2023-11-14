package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import fr.lacaleche.core.utils.seripet.Seripet;
import fr.lacaleche.core.utils.seripet.annotations.Serializer;
import fr.lacaleche.core.utils.seripet.exceptions.SerializationException;
import fr.lacaleche.core.utils.seripet.interfaces.CoreSerializer;
import fr.lacaleche.core.utils.seripet.interfaces.SerializedResult;
import fr.lacaleche.core.utils.seripet.interfaces.ISerializer;
import fr.lacaleche.core.utils.seripet.strategy.SeripetStrategyFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import org.joor.Reflect;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SerializerImpl implements ISerializer {

    private final SeripetStrategyFactory strategyFactory;

    public SerializerImpl() {
        this.strategyFactory = CoreSerializer.get().getFactory();
    }

    @Override
    public SerializedResult serialize(Object object) {
        try {
            return new SerializedResultImpl(this.processObject(object));
        } catch (SerializationException exception) {
            return new SerializedResultImpl(exception);
        }
    }

    @Override
    public ObjectNode processObject(Object object) throws SerializationException {
        final ObjectMapper mapper = new ObjectMapper();

        List<Serializer> serializers = this.getSerializers(object.getClass());
        if (serializers.isEmpty()) return null;

        ObjectNode objectNode = mapper.createObjectNode();
        Reflect reflect = Reflect.on(object);
        List<String> vars = serializers.stream()
                .flatMap(anno -> Arrays.stream(anno.variables()))
                .toList();

        if (vars.isEmpty()) throw new SerializationException("Their is no variables defined in your serializers for " + object.getClass().getName());

        vars.forEach(var -> {
            String fieldName = Iterables.get(Splitter.on('.').split(var), 0);
            Object fieldValue = reflect.fields().containsKey(fieldName) ? reflect.field(fieldName).get() : reflect.call(fieldName).get();

            if (fieldValue == null) {
                objectNode.set(fieldName, null);
                return;
            }

            SeripetStrategy<?> strategy = this.strategyFactory.getStrategies().stream().filter(seripetStrategy -> seripetStrategy.supports(fieldValue.getClass())).findFirst().orElse(null);
            if (strategy == null) {
                objectNode.set(fieldName, this.processObject(fieldValue));
                return;
            }

            strategy.serialize(fieldName, fieldValue, objectNode);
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
