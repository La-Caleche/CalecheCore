package fr.lacaleche.core.utils.sentry;

import io.sentry.SentryLevel;

public interface SentryAPI {
    
    void init();
    
    void captureException(Throwable exception);
    
    void captureMessage(String message);

    @Deprecated(
            forRemoval = true,
            since = "1.1.0"
    )
    void captureException(Throwable exception, SentryLevel level);
    
    void captureMessage(String message, SentryLevel level);
    
}
