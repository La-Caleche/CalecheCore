package fr.lacaleche.core;

import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.colors.AsciiColors;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

public interface CalecheCore<T> {

    public static String version = "@VERSION@";

    /**
     * TODO
     * */
    public JedisFactory getJedisFactory();

    /**
     * TODO
     * */
    public Config getConfig();

    /**
     * TODO
     * */
    public boolean inDev();

    /**
     * TODO
     * */
    public String getAppName();

    /**
     * TODO
     * */
    public ModelManager getModelManager();

    /**
     * Get logger
     *
     * @since 1.0.0
     *
     * @param child source of log
     * @return instance of child plugin logger
     * */
    public Logger getLogger(String color, String child);

    /**
     * Get logger
     *
     * @since 1.0.0
     *
     * @return instance of child plugin logger
     * */
    public Logger getLogger(String color);

    /**
     * Define logger for current APP
     *
     * @since 1.0.0
     *
     * @param logger new instance of logger
     * */
    public void setLogger(Logger logger);

    /**
     * TODO
     * */
    public T getDatabase();

    /**
     * TODO
     * */
    public void setDatabase(T dbManager);

    /**
     * TODO
     * */
    public void registerJedisFactory(JedisFactory factory);

    /**
     * Get listener manager that manage modules listeners
     *
     * @since 1.0.0
     *
     * */
    public IListenerManager getListenerManager();

    /**
     * TODO
     * */
    public void setListenerManager(IListenerManager manager);

    /**
     * Get transaction manager that manage transactions
     *
     * @since 1.0.0
     *
     * */
    public ITransactionManager getTransactionManager();

    /**
     * TODO
     * */
    public void setTransactionManager(ITransactionManager manager);

    /**
     * TODO
     * */
    public SentryAPI getSentry();

    /**
     * TODO
     * */
    public ICentralModuleManager getCentralModuleManager();

    public static CalecheCore get() {
        return CalecheCoreImpl.getCore();
    }

}
