import { LogId, setLevel as setLogLevel, setColorEnabled as setLogColorEnabled } from 'shared_modules/logger.js';

process.env.ENV = 'development';
process.env.NODE_ENV = 'development';

process.env.LOG_LEVEL = LogId.DEBUG;
process.env.LOG_COLOR_ENABLED = true;

setLogLevel(LogId.DEBUG);
setLogColorEnabled(true);