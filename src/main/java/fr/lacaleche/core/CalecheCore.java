package fr.lacaleche.core;

import fr.lacaleche.core.utils.jyaml.Config;
import fr.lacaleche.core.utils.sentry.SentryAPI;
import org.apache.logging.log4j.Logger;

public interface CalecheCore {

    public static String version = "@VERSION@";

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
    SentryAPI getSentry();

    public static CalecheCore get() {
        return CalecheCoreImpl.getCore();
    }

}
