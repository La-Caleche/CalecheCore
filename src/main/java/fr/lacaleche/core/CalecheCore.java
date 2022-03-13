package fr.lacaleche.core;

import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import org.apache.logging.log4j.Logger;

public interface CalecheCore<T> {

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
     * @param upper need to upper source or not
     * @return instance of child plugin logger
     * */
    Logger getLogger(String child, boolean upper);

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
    T getDatabase();

    /**
     * TODO
     * */
    void setDatabase(T dbManager);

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
