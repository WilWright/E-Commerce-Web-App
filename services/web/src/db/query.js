import logger from 'shared_modules/logger.js';
import { getRelativePath } from 'shared_modules/utils/paths.js';

import fs from 'fs';
import path from 'path';

import config from '../config.js';

export const queriesRoot = getRelativePath(import.meta.url, 'queries');

const sqlIdDelimiter = '.';

let pool;

export function getSqlId(sqlPath) {
  return sqlPath.replace('.sql', '').replaceAll(path.sep, sqlIdDelimiter);
}

export function getSqlIdPaths(sqlId) {
  return sqlId.split(sqlIdDelimiter);
}

function getSql(sqlPath) {
  return fs.readFileSync(sqlPath + '.sql', 'utf-8');
}

export function preloadSql(sqlId) {
  if (!sqlId) {
    logger.error('Invalid SQL path');
    return;
  }

  if (config.isProd && sqlId.includes('test')) {
    const sanitizedId = sqlId.replace(sqlIdDelimiter, '_');
    return `Stripped_test_query_in_production__${sanitizedId}__Wrap_caller_in_environment_check_if_cause_of_error`;
  }

  return parseSqlParameters(sqlId).sql;
}

export function parseSqlParameters(sqlId) {
  let data = {
    sql: '',
    parameters: []
  };

  const rawSql = getSql(path.join(queriesRoot, ...getSqlIdPaths(sqlId)));
  let parsedSql = '';
  // Replace {{parameters}} with $1, $2, etc.
  for (let i = 0; i < rawSql.length; i++) {
    const current = rawSql[i];
    if (current !== '{') {
      parsedSql += current;
      continue;
    }

    const next = rawSql[i + 1];
    if (next !== '{') {
      continue;
    }

    // We should be at a parameter, skip {{
    i += 2;

    let parameter = '';
    while (rawSql[i] !== '}') {
      parameter += rawSql[i];
      i++;
    }

    if (rawSql[i + 1] !== '}') {
      // Should be at a }}, but weren't for some reason
      logger.error(`Invalid SQL parameter syntax for ${parameter} at character ${i}, must be {{parameter}}`);
      return;
    }

    let parameterIndex = data.parameters.indexOf(parameter) + 1;
    if (parameterIndex === 0) {
      // Parameter not tracked yet, add it
      data.parameters.push(parameter);
      parameterIndex = data.parameters.length;
    }

    parsedSql += '$' + parameterIndex;

    // Skip }} for next loop
    i += 1;
  }

  data.sql = parsedSql;
  
  return data;
}

// Prevents circular dependency when generating queries.js
async function initPool() {
  if (!pool) {
    const db = await import('./db.js');
    pool = db.default;
  }
}

export async function query(query, client = null, parameters = null) {
  await initPool();
  const response = {};
  
  try {
    if (client) {
      response.result = await client.query(query, parameters);
    } else {
      response.result = await pool.query(query, parameters);
    }
  } catch (err) {
    response.error = err.message;
  }

  return response;
}

export async function queryTransaction(callback) {
  await initPool();
  const response = {};
  const client = await pool.connect();

  try {
    await client.query('BEGIN');
    response.result = await callback(client);
    await client.query('COMMIT');
  } catch (err) {
    await client.query('ROLLBACK');
    response.error = err.message;
  } finally {
    client.release();
  }

  return response;
}