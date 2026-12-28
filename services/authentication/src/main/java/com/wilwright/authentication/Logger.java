package com.wilwright.authentication;

import java.util.Arrays;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;

public class Logger {
    
    public static class LogException extends RuntimeException {
        public LogException(String message) {
            super(message, null, false, false);
        }
    }

    @AllArgsConstructor
    public enum LogLevel {
        TEST (LogColor.CYAN  , "[TEST]"),
        DEBUG(LogColor.GREEN , "###"),
        INFO (LogColor.BLUE  , "*"),
        WARN (LogColor.YELLOW, "!Warning!"),
        ERROR(LogColor.RED   , null);

        private final LogColor color;
        
        private final String prefix;
    }

    private enum LogColor {
        NONE  (0),
        RED   (31),
        GREEN (32),
        YELLOW(33),
        BLUE  (34),
        PURPLE(35),
        CYAN  (36);

        private final String colorCode;

        LogColor(int code) {
            this.colorCode = String.format("\u001B[%dm", code);
        }

        @Override
        public String toString() {
            return colorCode;
        }
    }

    private static LogLevel level = LogLevel.DEBUG;
    
    private static boolean colorEnabled;

    private static String colorText(String text, LogColor color) {
        return Arrays.stream(text.split("\n"))
            .map(line -> color.toString() + line + LogColor.NONE.toString())
            .collect(Collectors.joining("\n"));
    }

    public static void setLevel(LogLevel level) {
        Logger.level = level;
        Logger.info("Log Level: " + level);
    }

    public static void setColorEnabled(boolean enabled) {
        Logger.colorEnabled = enabled;
    }

    public static void test(String message) {
        test(message, null, false);
    }
    public static void test(String message, Object data) {
        test(message, data, false);
    }
    public static void test(String message, Object data, boolean trace) {
        log(LogLevel.TEST, message, data, trace);
    }

    public static void debug(String message) {
        debug(message, null, false);
    }
    public static void debug(String message, Object data) {
        debug(message, data, false);
    }
    public static void debug(String message, Object data, boolean trace) {
        log(LogLevel.DEBUG, message, data, trace);
    }

    public static void info(String message) {
        info(message, null, false);
    }
    public static void info(String message, Object data) {
        info(message, data, false);
    }
    public static void info(String message, Object data, boolean trace) {
        log(LogLevel.INFO, message, data, trace);
    }

    public static void warn(String message) {
        warn(message, null, false);
    }
    public static void warn(String message, Object data) {
        warn(message, data, false);
    }
    public static void warn(String message, Object data, boolean trace) {
        log(LogLevel.WARN, message, data, trace);
    }

    public static void error(Exception e) {
        error(e.getMessage(), null);
    }
    public static void error(String message) {
        error(message, null);
    }
    public static void error(String message, Object data) {
        log(LogLevel.ERROR, message, data, true);
    }

    private static void log(LogLevel level, String message, Object data, boolean trace) {
        if (level.ordinal() < Logger.level.ordinal()) {
            if (level == LogLevel.TEST) {
                error("Test logs should only be temporarily used in test environment, make sure to clean them up.");
            }

            return;
        }

        String fullLog = "";

        if (level.prefix != null) {
            fullLog += level.prefix + " ";
        }

        fullLog += message;

        if (data != null) {
            String stringData = data.toString();

            if (colorEnabled) {
                stringData = colorText(stringData, LogColor.PURPLE);
            }

            fullLog += "\n" + stringData;
        }

        if (trace) {
            final int removeLogLines = 4;
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();

            String stringStack = Arrays.stream(stack)
                .skip(removeLogLines)
                .map(line -> "\t" + line.toString())
                .collect(Collectors.joining("\n"));

            fullLog += "\n" + stringStack;
        }

        if (colorEnabled && level.color != null) {
            fullLog = colorText(fullLog, level.color);
        }

        if (level == LogLevel.ERROR) {
            throw new LogException(fullLog);
        }

        System.out.println(fullLog);
    }
}
