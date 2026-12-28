import { validateBool } from 'shared_modules/utils/validator.js';

import util from 'util';

export const LogId = Object.freeze({
  TEST : 'test',
  DEBUG: 'debug',
  INFO : 'info',
  WARN : 'warn',
  ERROR: 'error'
});

const getColorCode = (code) => `\x1b[${code}m`;
const LogColor = Object.freeze({
  NONE  : getColorCode(0),
  RED   : getColorCode(31),
  GREEN : getColorCode(32),
  YELLOW: getColorCode(33),
  BLUE  : getColorCode(34),
  PURPLE: getColorCode(35),
  CYAN  : getColorCode(36)
});

function colorText(text, colorCode) {
  return text
    .split('\n')
    .map(line => colorCode + line + LogColor.NONE)
    .join('\n');
}

const LogLevel = Object.freeze({
  TEST : Object.freeze({ id: LogId.TEST , order: 0, color: LogColor.CYAN  , prefix: '[TEST]' }),
  DEBUG: Object.freeze({ id: LogId.DEBUG, order: 1, color: LogColor.GREEN , prefix: '###' }),
  INFO : Object.freeze({ id: LogId.INFO , order: 2, color: LogColor.BLUE  , prefix: '*' }),
  WARN : Object.freeze({ id: LogId.WARN , order: 3, color: LogColor.YELLOW, prefix: '!Warning!' }),
  ERROR: Object.freeze({ id: LogId.ERROR, order: 4, color: LogColor.RED })
});

let config = {
  level: LogLevel.TEST,
  colorEnabled: false
};

export function setLevel(id = LogId.DEBUG) {
  const logLevel = Object.values(LogLevel).find(ll => ll.id === id);
  
  if (!logLevel) {
    logger.error(`Invalid Log ID: ${id}, must match [${Object.values(LogId)}]`);
    return;
  }

  config.level = logLevel

  logger.info(`Log Level: ${id}`);
}

export function setColorEnabled(enabled = false) {
  const validatedEnabled = validateBool(enabled);
  if (validatedEnabled.error) {
    logger.error(validatedEnabled.error);
    return;
  }

  config.colorEnabled = validatedEnabled;
}

function log(level, message, data, trace = false) {
  if (level.order < config.level.order) {
    if (level === LogLevel.TEST) {
      logger.error('Test logs should only be used temporarily, make sure to clean them up.');
    }

    return;
  }

  let fullLog = '';

  if (level.prefix !== undefined) {
    fullLog += level.prefix + ' ';
  }

  fullLog += message;

  if (data !== undefined) {
    let stringData = util.inspect(data, {
      compact: true
    });

    stringData = stringData.replaceAll('\\\\', '\\');

    if (config.colorEnabled) {
      stringData = colorText(stringData, LogColor.PURPLE);
    }

    fullLog += '\n' + stringData;
  }

  if (trace) {
    const removeLogLines = 3;
    let stack = new Error().stack.split('\n');
    stack = stack.slice(removeLogLines);
    stack = stack.join('\n');
    fullLog += '\n' + stack;
  }

  if (config.colorEnabled && level.color !== undefined) {
    fullLog = colorText(fullLog, level.color);
  }
  
  if (level === LogLevel.ERROR) {
    const error = new Error(fullLog);
    error.stack = '';
    throw error;
  }

  console.log(fullLog);
}

const logger = {
  test : (message, data, trace) => log(LogLevel.TEST , message, data, trace),
  debug: (message, data, trace) => log(LogLevel.DEBUG, message, data, trace),
  info : (message, data, trace) => log(LogLevel.INFO , message, data, trace),
  warn : (message, data, trace) => log(LogLevel.WARN , message, data, trace),
  error: (message, data       ) => log(LogLevel.ERROR, message, data, true)
};

export default logger;