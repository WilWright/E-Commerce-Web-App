import js from '@eslint/js';
import globals from 'globals';
import { defineConfig } from 'eslint/config';

export default defineConfig([
  {
    files: ['**/*.{js,mjs,cjs}'],
    plugins: { js },
    extends: ['js/recommended'],
    languageOptions: { globals: globals.node },
    rules: {
      'comma-dangle': ['error', 'never'],
      eqeqeq: ['error', 'always'],
      indent: ['error', 2],
      'no-unused-vars': ['warn', { argsIgnorePattern: '^_' }],
      'preserve-caught-error': false,
      quotes: ['error', 'single'],
      semi: ['error', 'always']
    }
  }
]);
