
import logger, { LogId, setLevel as setLogLevel, setColorEnabled as setLogColorEnabled } from 'shared_modules/logger.js';
import { validateBool, validateInt, validateString } from 'shared_modules/utils/validator.js';

export const Env = Object.freeze({
  TEST       : 'test',
  DEVELOPMENT: 'development',
  STAGING    : 'staging',
  PRODUCTION : 'production'
});

const ValidatedEnvKey = Object.freeze({
  ENV              : 'ENV',
  JWT_SECRET_KEY   : 'JWT_SECRET_KEY',
  LOG_LEVEL        : 'LOG_LEVEL',
  LOG_COLOR_ENABLED: 'LOG_COLOR_ENABLED'
});

const env = validateEnvVar(ValidatedEnvKey.ENV, Env, Env.DEVELOPMENT);

const config = Object.freeze({
  currentEnv: env,

  isTest: env === Env.TEST,
  isDev : env === Env.DEVELOPMENT,
  isStag: env === Env.STAGING,
  isProd: env === Env.PRODUCTION,

  jwtSecretKey: validateEnvString(ValidatedEnvKey.JWT_SECRET_KEY)
});

export function init() {
  setLogLevel(getLogLevelFromEnv());
  setLogColorEnabled(validateEnvBool(ValidatedEnvKey.LOG_COLOR_ENABLED));

  logger.info(`Environment: ${env}`);
};

function getLogLevelFromEnv() {
  let logLevel = validateEnvVar(ValidatedEnvKey.LOG_LEVEL, LogId, undefined);
  if (logLevel) {
    return logLevel;
  }
  
  // Use environment level
  logLevel = {
    [Env.TEST       ]: LogId.TEST,
    [Env.DEVELOPMENT]: LogId.DEBUG,
    [Env.STAGING    ]: LogId.DEBUG,
    [Env.PRODUCTION ]: LogId.INFO
  }[env] ?? LogId.DEBUG;

  logger.warn(`Setting LOG_LEVEL based on ENV (${env}): ${logLevel}`);
  
  return logLevel;
}

/* eslint-disable no-unused-vars */

function validateEnvBool(envKey, defaultValue = false) {
  const value = process.env[envKey];
  const validated = validateBool(value);
  if (validated.error) {
    logInvalidEnvWarning(envKey, value, defaultValue, '[true,false]');
    return defaultValue;
  }

  return validated;
}

function validateEnvInt(envKey, defaultValue = 0, min = Number.MIN_SAFE_INTEGER, max = Number.MAX_SAFE_INTEGER) {
  const value = process.env[envKey];
  const validated = validateInt(value, min, max);
  if (validated.error) {
    logInvalidEnvWarning(envKey, value, defaultValue, `${min} <= integer <= ${max}`);
    return defaultValue;
  }

  return validated;
}

function validateEnvString(envKey, defaultValue = null) {
  const value = process.env[envKey];
  const validated = validateString(value);
  if (validated.error) {
    logInvalidEnvWarning(envKey, value, defaultValue, 'non-empty string');
    return defaultValue;
  }

  return validated;
}

function validateEnvVar(envKey, obj, defaultValue) {
  const value = process.env[envKey];
  const key = value ? value.toUpperCase() : undefined;
  if (!Object.hasOwn(obj, key)) {
    logInvalidEnvWarning(envKey, value, defaultValue, `[${Object.values(obj)}]`);
    return defaultValue;
  }
  
  return obj[key];
}

function logInvalidEnvWarning(envKey, value, defaultValue, validExample) {
  const sanitizedValue = value || '*Missing';
  const log = `Invalid Environment Variable (${envKey}): ${sanitizedValue}, defaulting to ${defaultValue}. Must match: ${validExample}`;
  logger.warn(log);
}

/* eslint-enable no-unused-vars */

export default config;