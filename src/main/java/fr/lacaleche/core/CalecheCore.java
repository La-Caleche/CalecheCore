package fr.lacaleche.core;

import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.transaction.interfaces.ITransactionManager;
import org.apache.logging.log4j.Logger;

public interface CalecheCore {

    public static String version = "@VERSION@";

    /**
     * TODO
     * */
    JedisFactory getJedisFactory();

    /**
     * TODO
     * */
    Config getConfig();

    /**
     * TODO
     * */
    boolean inDev();

    /**
     * TODO
     * */
    String getAppName();

    /**
     * Get logger for Aldostra
     *
     * @since 1.0.0
     *
     * @param child source of log
     * @return instance of child plugin logger
     * */
    Logger getLogger(String child);

    /**
     * Get logger for Aldostra
     *
     * @since 1.0.0
     *
     * @return instance of child plugin logger
     * */
    Logger getLogger();

    /**
     * Define logger for current APP
     *
     * @since 1.0.0
     *
     * @param logger new instance of logger
     * */
    void setLogger(Logger logger);

    /**
     * Connect Core to SQL.
     *
     * @since 1.0.0
     *
     * @return true or false depend on connection succed or not
     * */
    boolean connectSql();

    /**
     * Disconnect SQL from all connections
     *
     * @since 1.0.0
     *
     * @return true or false depends on disconnection succeed or not
     * */
    boolean disconnectSql();

    /**
     * TODO
     * */
    void registerJedisFactory(JedisFactory factory);

    /**
     * Get listener manager that manage modules listeners
     *
     * @since 2.0.0
     *
     * */
    IListenerManager getListenerManager();

    /**
     * TODO
     * */
    void setListenerManager(IListenerManager manager);

    /**
     * Get transaction manager that manage transactions
     *
     * @since 2.0.0
     *
     * */
    ITransactionManager getTransactionManager();

    /**
     * TODO
     * */
    void setTransactionManager(ITransactionManager manager);

    /**
     * TODO
     * */
    SentryAPI getSentry();

    public static CalecheCore get() {
        return CalecheCoreImpl.getCore();
    }

}
