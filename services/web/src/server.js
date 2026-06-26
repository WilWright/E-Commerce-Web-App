import { init as initConfig } from './config.js';
initConfig();

import { init as initDb } from './db/db.js';
await initDb();

import logger from 'shared_modules/logger.js';

import express from 'express';
import eventEmitter from 'events';

import Routes from './routes/routes.js';
import routes from './routes/index.js';

const app = express();
app.use(express.json());

app.get('/health', (req, res) => {
  res.status(200).send('Ok');
});

app.use(Routes.HOME, routes);

app.get('/', (req, res) => {
  res.status(200).send('Success');
});

app.use((req, res) => {
  res.status(404).send('Page not found');
});

const port = process.env.PORT || 3000;
app.listen(port, () => logger.info(`Listening on port ${port}`));

/* const fs = require('fs');
fs.readdir('asdf', function(err, files) {
  if (err) console.log('Error', err);
  else console.log('Result', files);
}); */

const emitter = new eventEmitter();

emitter.on('asd', (arg) => { logger.debug(JSON.stringify(arg, null, 2), 'asdf', true); });
emitter.emit('asd', { id: 1, url: 'fff' });