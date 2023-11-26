package fr.lacaleche.core.databases.mysql.morph.parser.strategy;

import fr.lacaleche.core.databases.mysql.morph.parser.strategy.interfaces.SqlStrategy;
import fr.lacaleche.core.databases.mysql.morph.parser.strategy.strategies.DefaultStrategy;
import fr.lacaleche.core.databases.mysql.morph.parser.strategy.strategies.LdtStrategy;

import java.util.ArrayList;
import java.util.List;

public class SqlStrategyFactory {

    private final List<SqlStrategy<?, ?>> strategies;
    private final SqlStrategy<?, ?> defaultStrategy;

    public SqlStrategyFactory() {
        this.strategies = new ArrayList<>();
        this.defaultStrategy = new DefaultStrategy();

        strategies.add(new LdtStrategy());
    }

    public SqlStrategy<?, ?> getDefaultStrategy() {
        return defaultStrategy;
    }

    public List<SqlStrategy<?, ?>> getStrategies() {
        return strategies;
    }
}
