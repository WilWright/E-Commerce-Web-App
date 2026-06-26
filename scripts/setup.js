import logger from 'shared_modules/logger.js';
import { getRootPath } from 'shared_modules/utils/paths.js';

import fs from 'fs';
import path from 'path';

const deploymentPath = getRootPath('deployment');
const environmentPath = path.join(deploymentPath, 'environment');
const servicesPath = path.join(environmentPath, 'services');

const envIds = ['test', 'dev', 'stag', 'prod'];
const exampleEnvFile = '.env.example';

function copyExampleEnv(inPath) {
  const originalExample = fs.readFileSync(path.join(inPath, exampleEnvFile), 'utf8');

  for (const id of envIds) {
    const targetPath = path.join(inPath, `.env.${id}`);
    if (fs.existsSync(targetPath)) {
      logger.info(`Already Exists: ${targetPath}`);
      continue;
    }

    fs.writeFileSync(targetPath, originalExample.replaceAll('example', id));
    logger.info('Created', targetPath);
  }
}

copyExampleEnv(environmentPath);

for (const domain of fs.readdirSync(servicesPath)) {
  let domainPath = path.join(servicesPath, domain);
  const stats = fs.statSync(domainPath);
  if (stats.isDirectory()) {
    copyExampleEnv(domainPath);
  }
}
