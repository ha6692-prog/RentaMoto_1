package backend.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Centralized logging utility for the RENTAMOTO application
 */
public class Logger {

    public enum LogLevel {
        DEBUG, INFO, WARN, ERROR
    }

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    public static void info(String message) {
        log(LogLevel.INFO, message);
    }

    public static void warn(String message) {
        log(LogLevel.WARN, message);
    }

    public static void error(String message) {
        log(LogLevel.ERROR, message);
    }

    public static void error(String message, Throwable throwable) {
        log(LogLevel.ERROR, message + " - " + throwable.getMessage());
        throwable.printStackTrace();
    }

    private static void log(LogLevel level, String message) {
        String timestamp = LocalDateTime.now().format(formatter);
        String threadName = Thread.currentThread().getName();
        System.out.println(String.format("[%s] [%s] [%s] %s",
                timestamp, threadName, level.name(), message));
    }

    // Specific logging methods for different components
    public static void logDatabaseOperation(String operation, String table, boolean success) {
        if (success) {
            info("Database operation successful: " + operation + " on " + table);
        } else {
            error("Database operation failed: " + operation + " on " + table);
        }
    }

    public static void logBusinessOperation(String operation, String details, boolean success) {
        if (success) {
            info("Business operation successful: " + operation + " - " + details);
        } else {
            warn("Business operation failed: " + operation + " - " + details);
        }
    }

    public static void logUIEvent(String component, String action) {
        debug("UI Event: " + component + " -> " + action);
    }

    public static void logSynchronizationEvent(String event, String details) {
        info("🔄 Synchronization: " + event + " - " + details);
    }
}