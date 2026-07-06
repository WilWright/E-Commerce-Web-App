import { init as initConfig } from './config.js';
initConfig();

import { init as initDb } from './db/db.js';
await initDb();

import logger from 'shared_modules/logger.js';

import express from 'express';

import Routes from './routes/routes.js';
import routes from './routes/index.js';

const app = express();
app.use(express.json());

app.use(Routes.HOME, routes);

app.get('/health', (req, res) => {
  res.status(200).send('Ok');
});

app.use((req, res) => {
  res.status(404).send('Page not found');
});

const port = process.env.PORT || 3000;
app.listen(port, () => logger.info(`Listening on port ${port}`));