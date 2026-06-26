import logger from 'shared_modules/logger.js';
import { getRootPath } from 'shared_modules/utils/paths.js';

import fs from 'fs';
import path from 'path';

import { spawn } from 'child_process';

const deploymentPath = getRootPath('deployment');
const dockerPath = path.join(deploymentPath, 'docker');
const environmentPath = path.join(deploymentPath, 'environment');
const environmentServicesPath = path.join(environmentPath, 'services');

const Commands = Object.freeze({
  'test': getDockerComposeCommand(['base', 'test']),
  'dev' : getDockerComposeCommand(['base', 'dev' ]),
  'stag': getDockerComposeCommand(['base', 'stag']),
  'prod': getDockerComposeCommand(['base', 'prod'])
});

function getDockerComposeCommand(envIds) {
  // Get existing services in project
  let services = [];
  const projectServicesPath = getRootPath('services');
  for (const domain of fs.readdirSync(projectServicesPath)) {
    let domainPath = path.join(projectServicesPath, domain);
    const stats = fs.statSync(domainPath);
    if (stats.isDirectory()) {
      services.push(domain);
    }
  }

  // Get matching project and service environment files, and docker compose files
  let envCommands     = [];
  let composeCommands = [];
  if (envIds !== null && envIds.length > 0) {
    for (const id of envIds) {
      const fileName = `.env.${id}`;
  
      for (const domain of fs.readdirSync(environmentPath)) {
        if (domain === fileName) {
          const command = `--env-file ${path.join(environmentPath, fileName)}`;
          envCommands.push(command);
        }
      }
  
      for (const service of services) {
        const servicePath = path.join(environmentServicesPath, service);
        if (!fs.existsSync(servicePath)) {
          continue;
        }

        for (const domain of fs.readdirSync(servicePath)) {
          if (domain === fileName) {
            const command = `--env-file ${path.join(servicePath, fileName)}`;
            envCommands.push(command);
          }
        }
      }
  
      const command = `-f ${path.join(dockerPath, `docker-compose.${id}.yml`)}`;
      composeCommands.push(command);
    }

    envCommands     = envCommands    .join(' ');
    composeCommands = composeCommands.join(' ');
  }

  return `docker compose ${envCommands} ${composeCommands}`;
}

const targetCommand = 2; // npm run(0) deploy(1) [target](2)
const commandId = process.argv[targetCommand];

if (!Object.hasOwn(Commands, commandId)) {
  logger.error('Unknown command:', commandId);
  process.exit(1);
}

const additionalCommands = process.argv.slice(targetCommand + 1).join(' ');
const command = `${Commands[commandId]} ${additionalCommands}`;
logger.info('Running', command);

const proc = spawn(command, {
  stdio: 'inherit',
  shell: true
});

proc.on('exit', (code) => process.exit(code));