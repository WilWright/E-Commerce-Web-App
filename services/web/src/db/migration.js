import logger from 'shared_modules/logger.js';
import { getRelativePath } from 'shared_modules/utils/paths.js';

import fs from 'fs';
import path from 'path';

import Queries from './queries.js';
import { queryTransaction } from './query.js';

const migrationsRoot = getRelativePath(import.meta.url, 'migrations');

async function checkAndApplyMigrations() {
  const initMigrationFile = '000_init_migration.sql';

  const initResponse = await applyMigration(initMigrationFile);
  if (initResponse.error) {
    logger.error(initResponse.error);
    return;
  }

  const migrationsResponse = await Queries.migrations.select_all();
  if (migrationsResponse.error) {
    logger.error(migrationsResponse.error);
    return;
  }

  const versions = migrationsResponse.result.rows;
  const latestVersion = versions[versions.length - 1].version;
  logger.info(`DB migration version: ${latestVersion}`);

  const migrations = fs.readdirSync(migrationsRoot)
    .filter(f => f !== initMigrationFile && f.endsWith('.sql'))
    .sort();
  
  const latestIndex = migrations.indexOf(latestVersion);
  for (let i = latestIndex + 1; i < migrations.length; i++) {
    const migration = migrations[i];
    logger.info(`Applying migration: ${migration}`);

    const migrationResponse = await applyMigration(migration);
    if (migrationResponse.error) {
      logger.error(migrationResponse.error);
      return;
    }
  }
}

async function applyMigration(file) {
  const sql = fs.readFileSync(path.join(migrationsRoot, file), 'utf-8');

  const response = await queryTransaction(
    async (client) => {
      await client.query(sql);
      await Queries.migrations.insert_version(file, client);
    }
  );

  return response;
}

export default checkAndApplyMigrations;