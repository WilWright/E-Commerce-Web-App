import path from 'path';
import { fileURLToPath } from 'url';

export function getRootPath(...subPaths) {
  return path.join(process.cwd(), ...subPaths);
}

export function getRelativePath(metaUrl, ...subPaths) {
  const relativePath = path.relative(process.cwd(), fileURLToPath(metaUrl));
  if (!subPaths) {
    return relativePath;
  }

  return path.join(relativePath, '..', ...subPaths);
}
