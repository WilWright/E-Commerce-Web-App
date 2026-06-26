import logger from 'shared_modules/logger.js';

import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

export function createFileGenerator(originMetaUrl, targetFilePath) {
  const originPath = path.relative(process.cwd(), fileURLToPath(originMetaUrl));

  let text = `// Generated from ${originPath}\n`;

  return {
    getText() {
      return text;
    },
    setText(t) {
      text = t;
    },

    addText(t, trailingNewLines = 0, leadingNewLines = 1) {
      for (let i = 0; i < leadingNewLines; i++) {
        text += '\n';
      }

      text += t;

      for (let i = 0; i < trailingNewLines; i++) {
        text += '\n';
      }
    },

    write() {
      fs.writeFileSync(targetFilePath, text);
      logger.info(`Generated ${targetFilePath}`);
    }
  };
}