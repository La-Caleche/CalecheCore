package fr.lacaleche.core.utils.sentry;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.logger.Logger;
import io.sentry.Sentry;
import io.sentry.SentryLevel;

public class SentryAPIImpl implements SentryAPI {
    
    private static SentryAPI instance;
    
    public SentryAPIImpl() {
        instance = this;
    }
    
    public static SentryAPI getInstance() {
        return instance;
    }
    
    @Override
    public void init() {
        Sentry.init(options -> {
            options.setDsn(Core.get().getConfig().getString("sentry_dsn"));
            options.setEnvironment(Core.get().inDev() ? "development" : "production");
        });
    }
    
    @Override
    public void captureException(Throwable exception) {
        captureException(exception, SentryLevel.ERROR);
    }
    
    @Override
    public void captureMessage(String message) {
        captureMessage(message, SentryLevel.INFO);
    }
    
    @Override
    public void captureException(Throwable exception, SentryLevel level) {
        Sentry.captureException(exception, level);
        if (Core.get().inDev()) exception.printStackTrace();
    }
    
    @Override
    public void captureMessage(String message, SentryLevel level) {
        Sentry.captureMessage(message, level);
        if (Core.get().inDev()) Logger.log(level, message);
    }
}
