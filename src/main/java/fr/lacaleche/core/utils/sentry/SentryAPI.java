package fr.lacaleche.core.utils.sentry;

import io.sentry.SentryLevel;

public interface SentryAPI {
    
    void init();
    
    void captureException(Throwable exception);
    
    void captureMessage(String message);

    void captureMessage(String message, SentryLevel level);
    
}
