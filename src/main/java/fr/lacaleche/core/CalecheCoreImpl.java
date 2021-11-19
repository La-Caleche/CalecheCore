package fr.lacaleche.core;

import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import fr.lacaleche.core.utils.sentry.SentryAPIImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.util.Locale;

public class CalecheCoreImpl implements CalecheCore {

    private static CalecheCore core;

    private Logger    logger;
    private Config config;
    private SentryAPI sentryAPI;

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
