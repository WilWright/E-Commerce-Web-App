import Queries from '../services/web/src/db/queries.js';

//await Queries.migrations.insert_version('testV');
console.log((await Queries.migrations.select_all()).result);