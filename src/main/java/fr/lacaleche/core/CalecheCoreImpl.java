package fr.lacaleche.core;

import fr.lacaleche.core.databases.generic.interfaces.ModelManager;
import fr.lacaleche.core.databases.generic.ModelManagerImpl;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.modules.CentralModuleManager;
import fr.lacaleche.core.modules.interfaces.ICentralModuleManager;
import fr.lacaleche.core.modules.interfaces.IModule;
import fr.lacaleche.core.modules.interfaces.IModuleHandler;
import fr.lacaleche.core.utils.CalecheDebug;
import fr.lacaleche.core.utils.colors.AsciiColors;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import java.util.stream.Stream;

public class CalecheCoreImpl<T> implements CalecheCore<T> {

    private static CalecheCore core;

    private Logger    logger;
    private Config config;
    private SentryAPI sentryAPI;
    private T database;

    private IListenerManager listenerManager;
    private ITransactionManager transactionManager;
    private JedisFactory factory;
    private ModelManager modelManager;
    private ICentralModuleManager centralModuleManager;

    public CalecheCoreImpl() {
        core = this;

        this.config = new Config(new File("caleche.yml"));
        this.sentryAPI = new SentryAPIImpl();
        this.modelManager = new ModelManagerImpl();
        this.centralModuleManager = new CentralModuleManager();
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
    public Logger getLogger(String color, String child) {
        return LogManager.getLogger(color + StringUtils.capitalize(child) + AsciiColors.RESET);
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
    public Logger getLogger(String color) {
        StackTraceElement[] elems = Thread.currentThread().getStackTrace();
        Supplier<Stream<StackTraceElement>> filter = () -> Arrays.stream(elems).filter(e -> e.getClassName().startsWith("fr.lacaleche"));
        String className = filter.get().filter(e -> !e.getClassName().contains("core") && !e.getClassName().contains("pipe")).findFirst().orElse(filter.get().findFirst().get()).getClassName();

        if (this.getConfig().getBoolean("logPackage", false)) {
            return this.getLogger(color, className.length() >= 40 ? CalecheDebug.shortPackage(className) : className);
        }

        String[] splitted = className.split("\\.");
        return this.getLogger(color, splitted.length >= 3 ? splitted[2] : splitted[0]);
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
    public ICentralModuleManager getCentralModuleManager() {
        return this.centralModuleManager;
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
