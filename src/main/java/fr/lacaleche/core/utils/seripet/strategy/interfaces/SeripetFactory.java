package fr.lacaleche.core.utils.seripet.strategy.interfaces;

import com.fasterxml.jackson.databind.node.BaseJsonNode;

import java.util.List;
import java.util.Map;

public interface SeripetFactory {

    SeripetStrategy<? extends BaseJsonNode, ?> getDefaultStrategy();

    List<SeripetStrategy<? extends BaseJsonNode, ?>> getStrategies();

    <T extends SeripetStrategy<? extends BaseJsonNode, ?>> T getStrategy(Class<? extends T> clazz);

    Map<Class<?>, Class<?>> getInterfacedMapping();

    Map<String, Class<?>> getRelocatedMapping();

    void relocate(String from, Class<?> to);

    Class<?> getClass(String className) throws ClassNotFoundException;

}
