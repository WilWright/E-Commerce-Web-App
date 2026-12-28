import config, { init as initConfig } from './config.js';
initConfig();

import { init as initDb } from './db/db.js';
await initDb();

import logger from 'shared_modules/logger.js';

import express from 'express';
import cookieParser from 'cookie-parser';

import Routes from './routes/routes.js';
import { router } from './routes/routes.js';
import { router as authRouter } from './routes/authRoutes.js';

import StatusCode from './http/statusCodes.js';

init();

function init() {
  const app = express();
  app.use(express.json());
  app.use(cookieParser());
  
  app.use(Routes.Api.AUTH, authRouter);
  app.use(Routes.GET_HOME, router);
  
  app.get('/health', (_req, res) => {
    res.status(StatusCode.OK).send('Ok');
  });
  
  app.use((err, _req, res, _next) => {
    res.status(err.status || StatusCode.INTERNAL_SERVER_ERROR).json({
      error: 'Internal Server Error'
    });
  
    logger.error(err.message);
  });
  
  app.use((_req, res) => {
    res.status(StatusCode.NOT_FOUND).send('Page not found');
  });
  
  const port = process.env.PORT || 3000;
  app.listen(port, () => logger.info(`Listening on port ${port}`));
}

export function setErrorResponse(res, statusCode, err) {
  const json = { error: err.message };
  
  if (!config.isProd) {
    json.stack = err.stack;
  }

  return res.status(statusCode).json(json);
}