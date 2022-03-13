package fr.lacaleche.core.utils;

import fr.lacaleche.core.CalecheCore;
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
        CalecheCore.get().getLogger().info(message);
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
        CalecheCore.get().getLogger(source, false).info(message);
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
        CalecheCore.get().getLogger().info("[" + e.getStackTrace()[1].getFileName()+":"+e.getStackTrace()[1].getLineNumber() + "] "+message);
    }
    
    /**
     * Use to log an warning message.
     *
     * @since 1.0.0
     *
     * @param message message to log as warning.
     */
    public static void warning(String message) {
        CalecheCore.get().getLogger().warn(message);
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
        CalecheCore.get().getLogger(source, false).warn(message);
    }
    
    /**
     * Use to log an warning message. Alias for warning
     *
     * @since 1.0.0
     *
     * @param message message to log as warning.
     */
    public static void warn(String message) {
        CalecheCore.get().getLogger().warn(message);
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
        CalecheCore.get().getLogger(source, false).warn(message);
    }
    
    /**
     * Use to log an error message.
     *
     * @since 1.0.0
     *
     * @param message message to log as error.
     */
    public static void err(String message) {
        CalecheCore.get().getLogger().error(message);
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
        CalecheCore.get().getLogger(source, false).error(message);
    }
    
    /**
     * Use to log an fatal message.
     *
     * @since 1.0.0
     *
     * @param message message to log as fatal.
     */
    public static void fatal(String message) {
        CalecheCore.get().getLogger().fatal(message);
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
        CalecheCore.get().getLogger(source, false).fatal(message);
    }
    
    /**
     * Use to log a debug message.
     *
     * @since 1.0.0
     *
     * @param message message to log as debug.
     */
    public static void debug(String message) {
        CalecheCore.get().getLogger().debug(message);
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
        CalecheCore.get().getLogger(source, false).debug(message);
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
    
    /**
     * Log message from Level
     *
     * @since 1.0.0
     *
     * @param level specified level of current log message
     * @param message message to log as #level.
     */
    public static void log(Level level, String message) {
        CalecheCore.get().getLogger().log(level, message);
    }

}
