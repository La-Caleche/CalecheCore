package fr.lacaleche.core.utils.seripet.strategy.interfaces;

import java.util.List;
import java.util.Map;

public interface SeripetFactory {

    SeripetStrategy<?> getDefaultStrategy();

    List<SeripetStrategy<?>> getStrategies();

    Map<Class<?>, Class<?>> getInterfacedMapping();

    Map<String, Class<?>> getRelocatedMapping();

    void relocate(String from, Class<?> to);

    Class<?> getClass(String className) throws ClassNotFoundException;

}
