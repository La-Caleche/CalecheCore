package fr.lacaleche.core.utils;

import fr.lacaleche.core.CalecheCore;
import fr.lacaleche.core.utils.colors.AsciiColors;
import io.sentry.SentryLevel;
import org.apache.logging.log4j.Level;

/**
 * Logger class
 *
 * @author Malo ALLAIN
 * @since 1.0.0
 * */
public class Logger {
    
    /**
     * Use to log an Info message.
     *
     * @since 1.0.0
     *
     * @param message message to log as Info.
     */
    public static void info(String message) {
        CalecheCore.get().getLogger(AsciiColors.CYAN).info(message);
    }
    
    /**
     * Use to log an Info message.
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as Info.
     */
    public static void info(String source, String message) {
        CalecheCore.get().getLogger(AsciiColors.CYAN, source).info(message);
    }

    /**
     * Use to log an info WITH StackTrace
     *
     * @since 1.0.0
     *
     * @param message that'll be log.
     */
    public static void stack(String message) {
        Exception e = new Exception();
        CalecheCore.get().getLogger(AsciiColors.YELLOW).info("[" + e.getStackTrace()[1].getFileName()+":"+e.getStackTrace()[1].getLineNumber() + "] "+message);
    }
    
    /**
     * Use to log an warning message.
     *
     * @since 1.0.0
     *
     * @param message message to log as warning.
     */
    public static void warning(String message) {
        CalecheCore.get().getLogger(AsciiColors.YELLOW).warn(message);
    }
    
    /**
     * Use to log an warning message.
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as warning.
     */
    public static void warning(String source, String message) {
        CalecheCore.get().getLogger(AsciiColors.YELLOW, source).warn(message);
    }
    
    /**
     * Use to log an warning message. Alias for warning
     *
     * @since 1.0.0
     *
     * @param message message to log as warning.
     */
    public static void warn(String message) {
        CalecheCore.get().getLogger(AsciiColors.YELLOW).warn(message);
    }
    
    /**
     * Use to log an warning message. Alias for warning
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as warning.
     */
    public static void warn(String source, String message) {
        CalecheCore.get().getLogger(AsciiColors.YELLOW, source).warn(message);
    }
    
    /**
     * Use to log an error message.
     *
     * @since 1.0.0
     *
     * @param message message to log as error.
     */
    public static void err(String message) {
        CalecheCore.get().getLogger(AsciiColors.RED).error(message);
    }
    
    /**
     * Use to log an error message.
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as error.
     */
    public static void err(String source, String message) {
        CalecheCore.get().getLogger(AsciiColors.RED, source).error(message);
    }
    
    /**
     * Use to log an fatal message.
     *
     * @since 1.0.0
     *
     * @param message message to log as fatal.
     */
    public static void fatal(String message) {
        CalecheCore.get().getLogger(AsciiColors.RED).fatal(message);
    }
    
    /**
     * Use to log an fatal message.
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as fatal.
     */
    public static void fatal(String source, String message) {
        CalecheCore.get().getLogger(AsciiColors.RED, source).fatal(message);
    }

    /**
     * Use to log a debug message.
     *
     * @since 1.0.0
     *
     * @param message message to log as debug.
     */
    public static void debug(String message) {
        CalecheCore.get().getLogger(AsciiColors.GREEN).debug(message);
    }

    /**
     * Use to log a debug message.
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as debug.
     */
    public static void debug(String source, String message) {
        CalecheCore.get().getLogger(AsciiColors.GREEN, source).debug(message);
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @since 1.0.0
     *
     * @param message message to log as debug.
     */
    public static void customDebug(String message) {
        if (CalecheCore.get().inDev()) CalecheCore.get().getLogger(AsciiColors.GREEN).info(message);
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as debug.
     */
    public static void customDebug(String source, String message) {
        if (CalecheCore.get().inDev()) CalecheCore.get().getLogger(AsciiColors.GREEN, source).info(message);
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @since 1.0.0
     *
     * @param message message to log as debug.
     */
    public static void customDebugWCheck(String message) {
        if (CalecheCore.get().inDev() && CalecheCore.get().debugEnabled()) CalecheCore.get().getLogger(AsciiColors.GREEN).info(message);
    }

    /**
     * Use to log a custom debug message using Info.
     *
     * @since 1.0.0
     *
     * @param source source of log.
     * @param message message to log as debug.
     */
    public static void customDebugWCheck(String source, String message) {
        if (CalecheCore.get().inDev() && CalecheCore.get().debugEnabled()) CalecheCore.get().getLogger(AsciiColors.GREEN, source).info(message);
    }
    
    /**
     * Log message from Sentry Level
     *
     * @since 1.0.0
     *
     * @param level specified level of current log message
     * @param message message to log as #level.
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
     * @since 1.0.0
     *
     * @param level specified level of current log message
     * @param message message to log as #level.
     */
    public static void log(Level level, String message) {
        CalecheCore.get().getLogger(Logger.colorByLevel(level)).log(level, message);
    }

}
