package fr.lacaleche.core.utils.logger;

import fr.lacaleche.core.Core;
import fr.lacaleche.core.utils.colors.AsciiColors;
import io.sentry.SentryLevel;
import org.apache.logging.log4j.Level;

/**
 * Logger class
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 */
public class Logger {

    /**
     * Use to log an Info message.
     *
     * @param message message to log as Info.
     * @since 1.0.0
     */
    public static void info(String message, Object... args) {
        Core.get().getLogger(AsciiColors.CYAN).info(message.formatted(args));
    }

    /**
     * Use to log an Info message.
     *
     * @param source  source of log.
     * @param message message to log as Info.
     * @since 1.0.0
     */
    public static void info(Source source, String message, Object... args) {
        Core.get().getLogger(AsciiColors.CYAN, source.get()).info(message.formatted(args));
    }

    /**
     * Use to log an info WITH StackTrace
     *
     * @param message that'll be log.
     * @since 1.0.0
     */
    public static void stack(String message, Object... args) {
        Exception e = new Exception();
        Core.get().getLogger(AsciiColors.YELLOW).info("[" + e.getStackTrace()[1].getFileName() + ":" + e.getStackTrace()[1].getLineNumber() + "] " + message.formatted(args));
    }

    /**
     * Use to log an warning message.
     *
     * @param message message to log as warning.
     * @since 1.0.0
     */
    public static void warning(String message, Object... args) {
        Core.get().getLogger(AsciiColors.YELLOW).warn(message.formatted(args));
    }

    /**
     * Use to log an warning message.
     *
     * @param source  source of log.
     * @param message message to log as warning.
     * @since 1.0.0
     */
    public static void warning(Source source, String message, Object... args) {
        Core.get().getLogger(AsciiColors.YELLOW, source.get()).warn(message.formatted(args));
    }

    /**
     * Use to log an warning message. Alias for warning
     *
     * @param message message to log as warning.
     * @since 1.0.0
     */
    public static void warn(String message, Object... args) {
        Core.get().getLogger(AsciiColors.YELLOW).warn(message.formatted(args));
    }

    /**
     * Use to log an warning message. Alias for warning
     *
     * @param source  source of log.
     * @param message message to log as warning.
     * @since 1.0.0
     */
    public static void warn(Source source, String message, Object... args) {
        Core.get().getLogger(AsciiColors.YELLOW, source.get()).warn(message.formatted(args));
    }

    /**
     * Use to log an error message.
     *
     * @param message message to log as error.
     * @since 1.0.0
     */
    public static void err(String message, Object... args) {
        Core.get().getLogger(AsciiColors.RED).error(message.formatted(args));
    }

    /**
     * Use to log an error message.
     *
     * @param source  source of log.
     * @param message message to log as error.
     * @since 1.0.0
     */
    public static void err(Source source, String message, Object... args) {
        Core.get().getLogger(AsciiColors.RED, source.get()).error(message.formatted(args));
    }

    /**
     * Use to log an fatal message.
     *
     * @param message message to log as fatal.
     * @since 1.0.0
     */
    public static void fatal(String message, Object... args) {
        Core.get().getLogger(AsciiColors.RED).fatal(message.formatted(args));
    }

    /**
     * Use to log an fatal message.
     *
     * @param source  source of log.
     * @param message message to log as fatal.
     * @since 1.0.0
     */
    public static void fatal(Source source, String message, Object... args) {
        Core.get().getLogger(AsciiColors.RED, source.get()).fatal(message.formatted(args));
    }

    /**
     * Use to catch and log an error.
     *
     * @param message   message to log as fatal.
     * @param exception error to log.
     * @since 1.0.0
     */
    public static void catchThrowable(String message, Throwable exception, Object... args) {
        Core.get().getLogger(AsciiColors.RED).fatal(message.formatted(args), exception);
    }

    /**
     * Use to catch and log an error.
     *
     * @param source    source of log.
     * @param message   message to log as fatal.
     * @param exception error to log.
     * @since 1.0.0
     */
    public static void catchThrowable(Source source, String message, Throwable exception, Object... args) {
        Core.get().getLogger(AsciiColors.RED, source.get()).fatal(message.formatted(args), exception);
    }

    /**
     * Use to log a debug message.
     *
     * @param message message to log as debug.
     * @since 1.0.0
     */
    public static void nativeDebug(String message, Object... args) {
        Core.get().getLogger(AsciiColors.GREEN).debug(message.formatted(args));
    }

    /**
     * Use to log a debug message.
     *
     * @param source  source of log.
     * @param message message to log as debug.
     * @since 1.0.0
     */
    public static void nativeDebug(Source source, String message, Object... args) {
        Core.get().getLogger(AsciiColors.GREEN, source.get()).debug(message.formatted(args));
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @param message message to log as debug.
     * @since 1.0.0
     */
    public static void debug(String message, Object... args) {
        if (Core.get().conf().inDev()) Core.get().getLogger(AsciiColors.GREEN).info("[%s]: %s".formatted(Core.get().conf().instanceHash(), message.formatted(args)));
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @param source  source of log.
     * @param message message to log as debug.
     * @since 1.0.0
     */
    public static void debug(Source source, String message, Object... args) {
        if (Core.get().conf().inDev()) Core.get().getLogger(AsciiColors.GREEN, source.get()).info("[%s]: %s".formatted(Core.get().conf().instanceHash(), message.formatted(args)));
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @param message message to log as debug.
     * @since 1.0.0
     */
    public static void debugDev(String message, Object... args) {
        if (Core.get().conf().inDev() && Core.get().conf().debugEnabled()) Core.get().getLogger(AsciiColors.GREEN).info("[%s]: %s".formatted(Core.get().conf().instanceHash(), message.formatted(args)));
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @param source  source of log.
     * @param message message to log as debug.
     * @since 1.0.0
     */
    public static void debugDev(Source source, String message, Object... args) {
        if (Core.get().conf().inDev() && Core.get().conf().debugEnabled())
            Core.get().getLogger(AsciiColors.GREEN, source.get()).info("[%s]: %s".formatted(Core.get().conf().instanceHash(), message.formatted(args)));
    }

    /**
     * Log message from Sentry Level
     *
     * @param level   specified level of current log message
     * @param message message to log as #level.
     * @since 1.0.0
     */
    public static void log(SentryLevel level, String message) {
        Logger.log(switch (level) {
            case DEBUG -> Level.DEBUG;
            case INFO -> Level.INFO;
            case WARNING -> Level.WARN;
            case ERROR -> Level.ERROR;
            case FATAL -> Level.FATAL;
        }, message);
    }

    public static String colorByLevel(Level level) {
        return switch (level.getStandardLevel()) {
            case DEBUG -> AsciiColors.GREEN;
            case INFO -> AsciiColors.BLUE;
            case WARN -> AsciiColors.YELLOW;
            case ERROR -> AsciiColors.RED;
            case FATAL -> AsciiColors.RED;
            default -> AsciiColors.WHITE;
        };
    }

    /**
     * Log message from Level
     *
     * @param level   specified level of current log message
     * @param message message to log as #level.
     * @since 1.0.0
     */
    public static void log(Level level, String message, Object... args) {
        Core.get().getLogger(Logger.colorByLevel(level)).log(level, message.formatted(args));
    }

}
