package fr.lacaleche.core.databases.mysql;

import fr.lacaleche.core.databases.generic.interfaces.Database;
import fr.lacaleche.core.databases.mysql.models.SqlModel;
import fr.lacaleche.core.databases.mysql.morph.interfaces.Datastore;
import fr.lacaleche.core.databases.mysql.morph.parser.AbstractParser;
import fr.lacaleche.core.databases.mysql.morph.parser.interfaces.Parser;
import fr.lacaleche.core.databases.mysql.morph.parser.strategy.SqlStrategyFactory;
import fr.lacaleche.core.utils.commons.pairs.IPair;

import java.sql.Connection;
import java.util.List;

public interface SqlDatabase extends Database {

    String getName();

    boolean openConnection();

    boolean closeConnection(boolean systemExit);

    Datastore getDatastore();

    Connection getConnection();

    List<IPair<Integer, Class<? extends AbstractParser>>> getParsers();

    SqlStrategyFactory getSqlStrategyFactory();

    void addParser(Class<? extends AbstractParser> parser, int priority);

}
