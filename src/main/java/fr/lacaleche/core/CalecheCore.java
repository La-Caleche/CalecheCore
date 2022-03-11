package fr.lacaleche.core;

import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.models.interfaces.ModelManager;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.mongodb.DbManager;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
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
     * TODO
     * */
    ModelManager getModelManager();

    /**
     * Get logger
     *
     * @since 1.0.0
     *
     * @param child source of log
     * @return instance of child plugin logger
     * */
    Logger getLogger(String child);

    /**
     * Get logger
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
     * TODO
     * */
    DbManager getDbManager();

    /**
     * Connect Core to SQL.
     *
     * @since 1.0.0
     *
     * @return true or false depend on connection succed or not
     * */
    boolean connectSql(ClassLoader classLoader);

    /**
     * Disconnect SQL from all connections
     *
     * @since 1.0.0
     * */
    void disconnectSql();

    /**
     * TODO
     * */
    void registerJedisFactory(JedisFactory factory);

    /**
     * TODO
     * */
    IModuleHandler getModuleHandler();

    /**
     * TODO
     * */
    void setModuleHandler(IModuleHandler handler);


    /**
     * Get listener manager that manage modules listeners
     *
     * @since 1.0.0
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
     * @since 1.0.0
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
