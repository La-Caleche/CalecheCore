package fr.lacaleche.core.utils.seripet.strategy;

import com.fasterxml.jackson.databind.node.BaseJsonNode;
import fr.lacaleche.core.utils.logger.Logger;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetFactory;
import fr.lacaleche.core.utils.seripet.strategy.interfaces.SeripetStrategy;
import fr.lacaleche.core.utils.seripet.strategy.strategies.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SeripetStrategyFactory implements SeripetFactory {

    private final SeripetStrategy<? extends BaseJsonNode, ?> defaultStrategy;
    private final List<SeripetStrategy<? extends BaseJsonNode, ?>> strategies;
    private final Map<Class<?> , Class<?>> interfacedMapping;
    private final Map<String, Class<?>> relocatedMapping;

    public SeripetStrategyFactory() {
        this.strategies = new ArrayList<>();
        this.interfacedMapping = new HashMap<>();
        this.defaultStrategy = new DefaultStrategy<>();
        this.relocatedMapping = new HashMap<>();

        strategies.add(new JsonStrategy());
        strategies.add(new StringStrategy());
        strategies.add(new IntegerStrategy());
        strategies.add(new LongStrategy());
        strategies.add(new DoubleStrategy());
        strategies.add(new BooleanStrategy());
        strategies.add(new EnumStrategy());
        strategies.add(new SqlStrategy());
        strategies.add(new UUIDStrategy());
        strategies.add(new ListStrategy());
        strategies.add(new MapStrategy());
        strategies.add(new PairStrategy());
        strategies.add(new RecursedValueStrategy());
        strategies.add(this.defaultStrategy);

        interfacedMapping.put(Map.class, HashMap.class);
        interfacedMapping.put(List.class, ArrayList.class);
    }

    @Override
    public SeripetStrategy<? extends BaseJsonNode, ?> getDefaultStrategy() {
        return defaultStrategy;
    }

    @Override
    public List<SeripetStrategy<? extends BaseJsonNode, ?>> getStrategies() {
        return strategies;
    }

    @Override
    public <T extends SeripetStrategy<? extends BaseJsonNode, ?>> T getStrategy(Class<? extends T> clazz) {
        return (T) this.getStrategies().stream().filter(strategy -> clazz.isAssignableFrom(strategy.getClass())).findFirst().orElse(null);
    }

    @Override
    public Map<Class<?>, Class<?>> getInterfacedMapping() {
        return interfacedMapping;
    }

    @Override
    public Map<String, Class<?>> getRelocatedMapping() {
        return relocatedMapping;
    }

    @Override
    public void relocate(String from, Class<?> to) {
        if (relocatedMapping.containsKey(from)) {
            Logger.warning("Relocating %s to %s but it was already relocated to %s", from, to.getName(),
                    relocatedMapping.get(from).getName());
            return ;
        }
        relocatedMapping.put(from, to);
    }

    @Override
    public Class<?> getClass(String className) throws ClassNotFoundException {
        if (relocatedMapping.containsKey(className))
            return relocatedMapping.get(className);
        return Class.forName(className);
    }

}
