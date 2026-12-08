import { writeFileSync } from 'node:fs';
import { dirname, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const rawUrl = process.env.API_URL || process.env.FRONTEND_API_URL || '';
const apiBaseUrl = rawUrl.replace(/\/+$/, '');

const __dirname = dirname(fileURLToPath(import.meta.url));
const target = resolve(__dirname, '../src/environments/environment.prod.ts');

const content = `export const environment = {\n  apiBaseUrl: ${JSON.stringify(apiBaseUrl)},\n};\n`;
writeFileSync(target, content, 'utf8');
