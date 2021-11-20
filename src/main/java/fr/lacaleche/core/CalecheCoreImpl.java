package fr.lacaleche.core;

import com.mongodb.client.MongoCursor;
import fr.lacaleche.core.databases.mongodb.MongoClientImpl;
import fr.lacaleche.core.events.interfaces.IListenerManager;
import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.databases.mysql.SQLManager;
import fr.lacaleche.core.utils.redis.JedisFactory;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import fr.lacaleche.core.utils.redis.packet.transaction.interfaces.ITransactionManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.bson.Document;

import java.io.File;
import java.util.Locale;

public class CalecheCoreImpl implements CalecheCore {

    private static CalecheCore core;

    private Logger    logger;
    private Config config;
    private SentryAPI sentryAPI;

    private IListenerManager listenerManager;
    private ITransactionManager transactionManager;
    private JedisFactory factory;

    public CalecheCoreImpl() {
        core = this;

        this.config = new Config(new File("caleche.yml"));
        this.sentryAPI = new SentryAPIImpl();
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
    public Logger getLogger(String child) {
        return LogManager.getLogger(child.toUpperCase(Locale.ROOT));
    }

    @Override
    public boolean connectSql() {
        return SQLManager.setupConnection();
    }

    @Override
    public boolean disconnectSql() {
        return SQLManager.closeConnections();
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
        String[] splitted = elems[3].getClassName().split("\\.");
        return this.getLogger(splitted.length >= 3 ? splitted[2] : splitted[0]);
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
