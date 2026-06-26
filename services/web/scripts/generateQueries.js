import { getRootPath } from 'shared_modules/utils/paths.js';
import { createFileGenerator } from 'shared_modules/fileGeneration.js';

import fs from 'fs';
import path from 'path';
import util from 'util';

import { queriesRoot, getSqlId, getSqlIdPaths, parseSqlParameters } from '../src/db/query.js';

const objectCodeQuotePreserver = '.$.';

function loadSqlIds(parentPath, filePath = '', sqlIds = []) {
  for (const domain of fs.readdirSync(parentPath)) {
    let fullDomainPath = path.join(parentPath, domain);
    let domainPath = path.join(filePath, domain);

    const stats = fs.statSync(fullDomainPath);
    if (stats.isDirectory()) {
      loadSqlIds(fullDomainPath, domainPath, sqlIds);
    } else if (stats.isFile()) {
      sqlIds.push(getSqlId(domainPath));
    }
  }

  return sqlIds;
}

function preserveObjectCodeString(s) {
  return `${objectCodeQuotePreserver}${s}${objectCodeQuotePreserver}`;
}

function getObjectCode(obj) {
  const code = util.inspect(obj, {
    compact: false
  });

  return code
    .replaceAll('"', '')
    .replaceAll('\'', '')
    .replaceAll(objectCodeQuotePreserver, '\'')
    .replaceAll('{', 'Object.freeze({')
    .replaceAll('}', '})');
}

const queryIds = loadSqlIds(queriesRoot);
const queryIdsCode = queryIds
  .map(q => `  '${q}'`)
  .join(',\n');

const queries = {};
for (const id of queryIds) {
  const idPaths = getSqlIdPaths(id);

  // Construct nested object from flat ID path
  let obj = queries;
  for (const path of idPaths.slice(0, -1)) {
    obj[path] ??= {};
    obj = obj[path];
  }

  // Get parameters for query and create syntax 
  const parameters = parseSqlParameters(id).parameters;
  let parametersCode = 'client = null';
  let parametersArray = '';
  if (parameters.length > 0) {
    const p = parameters.join(', ');
    parametersCode = `${p}, ${parametersCode}`;
    parametersArray = `, [${p}]`;
  }

  // Set function at resolution of object path
  const pathResolution = idPaths[idPaths.length - 1];
  obj[pathResolution] = `async (${parametersCode}) => query(queryData[${preserveObjectCodeString(id)}], client${parametersArray})`;
}

const queriesCode = getObjectCode(queries);

const fileGenerator = createFileGenerator(import.meta.url, getRootPath('services', 'web', 'src', 'db', 'queries.js'));
fileGenerator.addText('import { preloadSql, query } from \'./query.js\';', 1);

fileGenerator.addText('const queryIds = [');
fileGenerator.addText(queryIdsCode);
fileGenerator.addText('];', 1);

fileGenerator.addText('let queryData = {};');
fileGenerator.addText('for (const id of queryIds) {');
fileGenerator.addText('  queryData[id] = preloadSql(id);');
fileGenerator.addText('}');
fileGenerator.addText('queryData = Object.freeze(queryData);', 1);

fileGenerator.addText(`const Queries = ${queriesCode};`, 1);

fileGenerator.addText('export default Queries;');

fileGenerator.write();