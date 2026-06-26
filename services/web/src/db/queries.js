// Generated from services\web\scripts\generateQueries.js

import { preloadSql, query } from './query.js';

const queryIds = [
  'init',
  'migrations.insert_version',
  'migrations.select_all',
  'test.select_test'
];

let queryData = {};
for (const id of queryIds) {
  queryData[id] = preloadSql(id);
}
queryData = Object.freeze(queryData);

const Queries = Object.freeze({
  init: async (client = null) => query(queryData['init'], client),
  migrations: Object.freeze({
    insert_version: async (version, client = null) => query(queryData['migrations.insert_version'], client, [version]),
    select_all: async (client = null) => query(queryData['migrations.select_all'], client)
  }),
  test: Object.freeze({
    select_test: async (client = null) => query(queryData['test.select_test'], client)
  })
});

export default Queries;