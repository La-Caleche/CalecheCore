package fr.lacaleche.core;

import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.databases.generic.ModelManagerImpl;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.Locale;

public class CalecheCoreImpl<T> implements CalecheCore<T> {

    private static CalecheCore core;

    private Logger    logger;
    private Config config;
    private SentryAPI sentryAPI;
    private T database;

    private IModuleHandler moduleHandler;
    private IListenerManager listenerManager;
    private ITransactionManager transactionManager;
    private JedisFactory factory;
    private ModelManager modelManager;

    public CalecheCoreImpl() {
        core = this;

        this.config = new Config(new File("caleche.yml"));
        this.sentryAPI = new SentryAPIImpl();
        this.modelManager = new ModelManagerImpl();
    }

    @Override
    public Config getConfig() {
        return config;
    }

    @Override
    public String getAppName() {
        return getConfig().getString("app_name", "42");
    }

    @Override
    public boolean inDev() {
        return getConfig().getBoolean("dev", false);
    }

    @Override
    public ModelManager getModelManager() {
        return modelManager;
    }

    @Override
    public Logger getLogger(String child, boolean upper) {
        return LogManager.getLogger(upper ? child.toUpperCase(Locale.ROOT) : child);
    }

    @Override
    public T getDatabase() {
        return this.database;
    }

    @Override
    public void setDatabase(T dbManager) {
        this.database = dbManager;
    }

    @Override
    public void registerJedisFactory(JedisFactory factory) {
        this.factory = factory;
    }

    @Override
    public JedisFactory getJedisFactory() {
        return factory;
    }

    @Override
    public Logger getLogger() {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        String className = elems[3].getClassName();

        if (this.getConfig().getBoolean("logPackage", false)) {
            return this.getLogger(className.length() >= 40 ? CalecheDebug.shortPackage(className) : className, false);
        }

        String[] splitted = className.split("\\.");
        return this.getLogger(splitted.length >= 3 ? splitted[2] : splitted[0], true);
    }

    @Override
    public void setLogger(Logger logger) {
        this.logger = logger;
    }

    @Override
    public SentryAPI getSentry() {
        return this.sentryAPI;
    }

    @Override
    public IListenerManager getListenerManager() {
        return listenerManager;
    }

    @Override
    public void setListenerManager(IListenerManager listenerManager) {
        this.listenerManager = listenerManager;
    }

    @Override
    public ITransactionManager getTransactionManager() {
        return this.transactionManager;
    }

    @Override
    public void setTransactionManager(ITransactionManager manager) {
        this.transactionManager = manager;
    }

    @Override
    public IModuleHandler getModuleHandler() {
        return moduleHandler;
    }

    @Override
    public void setModuleHandler(IModuleHandler handler) {
        this.moduleHandler = handler;
    }

    public static CalecheCore getCore() {
        if (validateCore())
            return core;
        else return new CalecheCoreImpl();
    }

    private static boolean validateCore() {
        if (core == null) return false;
        return true;
    }

}
