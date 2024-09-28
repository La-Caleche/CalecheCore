package fr.lacaleche.core.utils.logger;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.colors.AsciiColors;
import io.sentry.SentryLevel;
import org.apache.logging.log4j.Level;

public class Logger {

    private static void log(Level level, Source source, String message, Object... args) {
        String color = getColorByLevel(level);
        String formattedMessage = String.format(message, args);
        if (source != null) {
            Core.get().getLogger(color, source.get()).log(level, formattedMessage);
        } else {
            Core.get().getLogger(color).log(level, formattedMessage);
        }
    }

    public static String getColorByLevel(Level level) {
        return switch (level.getStandardLevel()) {
            case DEBUG -> AsciiColors.GREEN;
            case INFO -> AsciiColors.BLUE;
            case WARN -> AsciiColors.YELLOW;
            case ERROR -> AsciiColors.RED;
            case FATAL -> AsciiColors.RED;
            default -> AsciiColors.WHITE;
        };
    }

    // Info methods
    public static void info(String message, Object... args) {
        log(Level.INFO, null, message, args);
    }

    public static void info(Source source, String message, Object... args) {
        log(Level.INFO, source, message, args);
    }

    // Warn methods
    public static void warning(String message, Object... args) {
        log(Level.WARN, null, message, args);
    }

    public static void warning(Source source, String message, Object... args) {
        log(Level.WARN, source, message, args);
    }

    // Error methods
    public static void error(String message, Object... args) {
        log(Level.ERROR, null, message, args);
    }

    public static void error(Source source, String message, Object... args) {
        log(Level.ERROR, source, message, args);
    }

    // Fatal methods
    public static void fatal(String message, Object... args) {
        log(Level.FATAL, null, message, args);
    }

    public static void fatal(Source source, String message, Object... args) {
        log(Level.FATAL, source, message, args);
    }

    // Catch Throwable methods
    public static void catchThrowable(String message, Throwable exception, Object... args) {
        String formattedMessage = String.format(message, args);
        Core.get().getLogger(AsciiColors.RED).fatal(formattedMessage, exception);
    }

    public static void catchThrowable(Source source, String message, Throwable exception, Object... args) {
        String formattedMessage = String.format(message, args);
        Core.get().getLogger(AsciiColors.RED, source.get()).fatal(formattedMessage, exception);
    }

    // Stack method
    public static void stack(String message, Object... args) {
        Exception e = new Exception();
        StackTraceElement caller = e.getStackTrace()[1];
        String formattedMessage = String.format("[%s:%d] %s", caller.getFileName(), caller.getLineNumber(), String.format(message, args));
        Core.get().getLogger(AsciiColors.YELLOW).info(formattedMessage);
    }

    // Debug methods
    public static void debug(String message, Object... args) {
        logDebug(false, null, message, args);
    }

    public static void debug(Source source, String message, Object... args) {
        logDebug(false, source, message, args);
    }

    public static void debugDev(String message, Object... args) {
        logDebug(true, null, message, args);
    }

    public static void debugDev(Source source, String message, Object... args) {
        logDebug(true, source, message, args);
    }

    private static void logDebug(boolean checkDebugEnabled, Source source, String message, Object... args) {
        boolean shouldLog = Core.get().conf().inDev() && (!checkDebugEnabled || Core.get().conf().debugEnabled());
        if (shouldLog) {
            String formattedMessage = String.format("[%s]: %s", Core.get().conf().instanceHash(), String.format(message, args));
            if (source != null) {
                Core.get().getLogger(AsciiColors.GREEN, source.get()).info(formattedMessage);
            } else {
                Core.get().getLogger(AsciiColors.GREEN).info(formattedMessage);
            }
        }
    }

    // Method to log messages based on SentryLevel
    public static void log(SentryLevel level, String message) {
        Level logLevel = mapSentryLevel(level);
        log(logLevel, null, message);
    }

    public static Level mapSentryLevel(SentryLevel level) {
        return switch (level) {
            case DEBUG -> Level.DEBUG;
            case INFO -> Level.INFO;
            case WARNING -> Level.WARN;
            case ERROR -> Level.ERROR;
            case FATAL -> Level.FATAL;
        };
    }

}
