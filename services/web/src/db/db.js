import logger from 'shared_modules/logger.js';

import pg from 'pg';
const { Pool } = pg;

import Queries from './queries.js';

import checkAndApplyMigrations from './migration.js';

const env = process.env;
process.env.DB_URL = `postgres://${env.DB_USER}:${env.DB_PASSWORD}` +
                     `@${env.DB_HOST}:${env.DB_PORT}/${env.DB_NAME}`;
                     
const validateVar = (v, hideValidValue = false) => v ? (hideValidValue ? '*Valid' : v) : '*Invalid';
const connectionLog = Object.freeze({
  Name    : validateVar(env.DB_NAME),
  Host    : validateVar(env.DB_HOST),
  Port    : validateVar(env.DB_PORT),
  User    : validateVar(env.DB_USER),
  Password: validateVar(env.DB_PASSWORD, true)
});

const pool = new Pool({
  connectionString: process.env.DB_URL
});

export async function init() {
  await connect();
  await checkAndApplyMigrations();
  logger.info('DB initialized');
}

async function connect() {
  logger.info('Connecting to DB ...', connectionLog);

  const retries = 10;
  const backoff = 1.5;
  let delay = 1000;

  for (let i = 1; i <= retries; i++) {
    try {
      await pool.query(Queries.init);
      logger.info('DB connected');
      return;
    } catch (err) {
      logger.warn(`Retrying DB connection (${i}/${retries}) ...`, `Error: ${err.message}`);
      await new Promise(res => setTimeout(res, delay));
      delay *= backoff;
    }
  }

  logger.error('DB not ready');
}

export default pool;