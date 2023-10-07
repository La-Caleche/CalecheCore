package fr.lacaleche.core.utils.seripet.strategy;

import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import fr.lacaleche.core.utils.seripet.strategy.strategies.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SeripetStrategyFactory {

    private final List<SeripetStrategy<?>> strategies;
    private final Map<Class<?> , Class<?>> interfacedMapping;

    public SeripetStrategyFactory() {
        this.strategies = new ArrayList<>();
        this.interfacedMapping = new HashMap<>();

        strategies.add(new StringStrategy());
        strategies.add(new IntegerStrategy());
        strategies.add(new DoubleStrategy());
        strategies.add(new BooleanStrategy());
        strategies.add(new EnumStrategy());
        strategies.add(new ListStrategy());
        strategies.add(new MapStrategy());

        interfacedMapping.put(Map.class, HashMap.class);
        interfacedMapping.put(List.class, ArrayList.class);
    }

    public List<SeripetStrategy<?>> getStrategies() {
        return strategies;
    }

    public Map<Class<?>, Class<?>> getInterfacedMapping() {
        return interfacedMapping;
    }
}
