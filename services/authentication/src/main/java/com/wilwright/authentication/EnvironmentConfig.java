package com.wilwright.authentication;

import java.time.Duration;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.wilwright.authentication.Logger.LogLevel;

import lombok.Getter;

public class EnvironmentConfig {
    private enum Env {
        TEST,
        DEVELOPMENT,
        STAGING,
        PRODUCTION
    }

    private enum ValidatedEnvKey {
        EMAIL_LINK_ROUTE,
        EMAIL_SERVICE_ADDRESS,

        ENV,

        HASHING_SECRET_KEY,

        JWT_EXPIRE_TIME,
        JWT_ISSUER,
        JWT_SECRET_KEY,
        
        LOG_LEVEL,
        LOG_COLOR_ENABLED,

        RECENT_LOGIN_TIME,
        
        REFRESH_TOKEN_EXPIRE_TIME,

        REGISTER_OWNER_SECRET_KEY,
        
        USER_VERIFICATION_TOKEN_EXPIRE_TIME
    };

    public enum Profile {
        LOCAL,
        DEPLOYED;

        @Override
        public String toString() {
            return super.toString().toLowerCase();
        }
    }

    @Getter
    private static Env currentEnv;

    @Getter
    public static boolean isTest;

    @Getter
    public static boolean isDev;

    @Getter
    public static boolean isStag;

    @Getter
    public static boolean isProd;

    @Getter
    private static String hashingSecretKey;
    
    @Getter
    private static int jwtExpireTime;

    @Getter
    private static String jwtIssuer;
    
    @Getter
    private static String jwtSecretKey;
    
    @Getter
    private static int recentLoginTime;

    @Getter
    private static int refreshTokenExpireTime;

    @Getter
    private static int userVerificationTokenExpireTime;

    @Getter
    private static String registerOwnerSecretKey;

    @Getter
    private static String emailLinkRoute;

    @Getter
    private static String emailServiceAddress;

    public static void init() {
        currentEnv = validateEnvEnum(ValidatedEnvKey.ENV, Env.class, Env.DEVELOPMENT);

        isTest = currentEnv == Env.TEST;
        isDev  = currentEnv == Env.DEVELOPMENT;
        isStag = currentEnv == Env.STAGING;
        isProd = currentEnv == Env.PRODUCTION;
        
        Logger.setLevel(getLogLevelFromEnvironment());
        Logger.setColorEnabled(validateEnvBoolean(ValidatedEnvKey.LOG_COLOR_ENABLED));

        hashingSecretKey = validateEnvString(ValidatedEnvKey.HASHING_SECRET_KEY);

        jwtExpireTime = validateEnvInt(ValidatedEnvKey.JWT_EXPIRE_TIME,
            (int)Duration.ofMinutes(15).getSeconds());
        jwtIssuer = validateEnvString(ValidatedEnvKey.JWT_ISSUER);
        jwtSecretKey = validateEnvString(ValidatedEnvKey.JWT_SECRET_KEY);
        
        refreshTokenExpireTime = validateEnvInt(ValidatedEnvKey.REFRESH_TOKEN_EXPIRE_TIME,
            (int)Duration.ofDays(30).getSeconds());

        userVerificationTokenExpireTime = validateEnvInt(ValidatedEnvKey.USER_VERIFICATION_TOKEN_EXPIRE_TIME,
            (int)Duration.ofMinutes(10).getSeconds());
        
        recentLoginTime = validateEnvInt(ValidatedEnvKey.RECENT_LOGIN_TIME,
            (int)Duration.ofMinutes(15).getSeconds());

        registerOwnerSecretKey = validateEnvString(ValidatedEnvKey.REGISTER_OWNER_SECRET_KEY);

        emailLinkRoute = getEnvValue(ValidatedEnvKey.EMAIL_LINK_ROUTE);
        emailServiceAddress = validateEnvString(ValidatedEnvKey.EMAIL_SERVICE_ADDRESS);

        Logger.info("Environment: " + currentEnv);
    }
    
    private static LogLevel getLogLevelFromEnvironment() {
        LogLevel logLevel = validateEnvEnum(ValidatedEnvKey.LOG_LEVEL, LogLevel.class, null);
        if (logLevel != null) {
            return logLevel;
        }
        
        logLevel = switch (currentEnv) {
            case TEST        -> LogLevel.TEST;
            case DEVELOPMENT -> LogLevel.DEBUG;
            case STAGING     -> LogLevel.DEBUG;
            case PRODUCTION  -> LogLevel.INFO;
            default -> LogLevel.DEBUG;
        };

        Logger.warn(String.format("Setting LOG_LEVEL based on ENV (%s): %s", 
            currentEnv.toString().toLowerCase(), logLevel.toString().toLowerCase()));
        
        return logLevel;
    }

    private static String getEnvValue(ValidatedEnvKey envKey) {
        return System.getenv(envKey.toString());
    }

    private static boolean validateEnvBoolean(ValidatedEnvKey envKey) {
        return validateEnvBoolean(envKey, false);
    }
    private static boolean validateEnvBoolean(ValidatedEnvKey envKey, boolean defaultValue) {
        String value = getEnvValue(envKey);
        String warning = getInvalidEnvWarning(envKey, value, String.valueOf(defaultValue), "[true,false]");
        if (value == null) {
            Logger.warn(warning);
            return defaultValue;
        }

        if (value.equals("true")) {
            return true;
        }

        if (value.equals("false")) {
            return false;
        }

        Logger.warn(warning);
        return defaultValue;
    }

    @SuppressWarnings("unused")
    private static int validateEnvInt(ValidatedEnvKey envKey) {
        return validateEnvInt(envKey, 0);
    }
    private static int validateEnvInt(ValidatedEnvKey envKey, int defaultValue) {
        String value = getEnvValue(envKey);
        String warning = getInvalidEnvWarning(envKey, value, String.valueOf(defaultValue), "integer");
        if (value == null) {
            Logger.warn(warning);
            return defaultValue;
        }

        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            Logger.warn(warning);
            return defaultValue;
        }
    }

    private static String validateEnvString(ValidatedEnvKey envKey) {
        return validateEnvString(envKey, null);    
    }
    private static String validateEnvString(ValidatedEnvKey envKey, String defaultValue) {
        String value = getEnvValue(envKey);
        if (value == null || value.isBlank()) {
            String warning = getInvalidEnvWarning(envKey, value, defaultValue, "string");
            Logger.warn(warning);
            return defaultValue;
        }

        return value;
    }

    @SuppressWarnings("unused")
    private static <E extends Enum<E>> E validateEnvEnum(ValidatedEnvKey envKey, Class<E> enumClass) {
        return validateEnvEnum(envKey, enumClass, null);
    }
    private static <E extends Enum<E>> E validateEnvEnum(ValidatedEnvKey envKey, Class<E> enumClass, E defaultValue) {
        String value = getEnvValue(envKey);
        String defaultValueWarning = defaultValue == null ? "null" : defaultValue.toString().toLowerCase();

        String validExample = Arrays.stream(enumClass.getEnumConstants())
            .map(e -> e.name().toLowerCase())
            .collect(Collectors.joining(","));
        validExample = "[" + validExample + "]";

        String warning = getInvalidEnvWarning(envKey, value, defaultValueWarning, validExample);
        if (value == null) {
            Logger.warn(warning);
            return defaultValue;
        }

        for (E constant : enumClass.getEnumConstants()) {
            if (constant.name().toLowerCase().equals(value)) {
                return constant;
            }
        }

        Logger.warn(warning);
        return defaultValue;
    }

    private static String getInvalidEnvWarning(ValidatedEnvKey envKey, String value, String defaultValue, String validExample) {
        String sanitizedValue = value == null || value.isBlank() ? "*Missing" : value;
        return String.format("Invalid Environment Variable (%s): %s, defaulting to %s. Must match: %s",
            envKey,
            sanitizedValue,
            defaultValue,
            validExample
        );
    }
}
