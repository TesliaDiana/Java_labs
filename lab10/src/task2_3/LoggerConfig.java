package task2_3;

import java.io.IOException;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public final class LoggerConfig {

    private static final String LOGGER_NAME = "Lab10CipherDemoLogger";
    private static final String LOG_FILE_NAME = "application.log";
    private static boolean initialized = false;

    private LoggerConfig() {
    }

    public static synchronized Logger getLogger() {
        Logger logger = Logger.getLogger(LOGGER_NAME);
        if (!initialized) {
            configure(logger);
            initialized = true;
        }
        return logger;
    }

    private static void configure(Logger logger) {
        logger.setUseParentHandlers(false);
        // Logger accepts FINE and higher (FINER and FINEST are dropped)
        logger.setLevel(Level.FINE);

        // Console receives WARNING and SEVERE only
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.WARNING);
        consoleHandler.setFormatter(new SimpleFormatter());
        logger.addHandler(consoleHandler);

        // File receives INFO, WARNING, and SEVERE (FINE is dropped)
        try {
            FileHandler fileHandler = new FileHandler(LOG_FILE_NAME, true);
            fileHandler.setLevel(Level.INFO);
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
        } catch (IOException e) {
            System.err.println("Failed to initialize file handler: " + e.getMessage());
        }
    }

    public static synchronized void closeHandlers() {
        Logger logger = Logger.getLogger(LOGGER_NAME);
        for (Handler handler : logger.getHandlers()) {
            handler.flush();
            handler.close();
            logger.removeHandler(handler);
        }
        initialized = false;
    }
}
