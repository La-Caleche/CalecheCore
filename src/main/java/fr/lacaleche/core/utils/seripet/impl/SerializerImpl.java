package fr.lacaleche.core.utils.seripet.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.BaseJsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.logger.Source;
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

    private ObjectNode processObject(Object object) throws SerializationException {
        SeripetStrategy<? extends BaseJsonNode, ?> strategy = this.strategyFactory.getStrategies().stream()
                .filter(seripetStrategy -> seripetStrategy.supports(object.getClass())).findFirst()
                .orElse(this.strategyFactory.getDefaultStrategy());
        Logger.customDebugWCheck(Source.at("Serializer Processing Object"), "Strategy for %s is %s", object.getClass().getName(), strategy.getClass().getName());
        BaseJsonNode node = strategy.serialize(object);

        if (!(node instanceof ObjectNode objectNode)) {
            throw new SerializationException("Strategy did not return an ObjectNode");
        }

        objectNode.put("__strategy", strategy.getClass().getName());
        if (!objectNode.has("__class"))
            objectNode.put("__class", object.getClass().getName());
        return objectNode;
    }



}
