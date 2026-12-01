#!/usr/bin/env node

import { cpSync, mkdirSync, statSync } from 'node:fs';
import { dirname, resolve, sep } from 'node:path';
import { fileURLToPath } from 'node:url';

const packageRoot = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const sharedDataRoot = resolve(packageRoot, '..', 'shared-data');
const destinationRoot = resolve(packageRoot, 'dist', 'shared-data');

const runtimeSources = [
  'banxico',
  'cnbv',
  'ift',
  'inegi',
  'mexico',
  'sat',
  'sepomex',
  'imss-catalogs.json',
  'imss-tables.json',
  'isr-tables.json',
  'resico-tables.json',
];

// JSON catalogs everywhere, plus the official SAT XSLT/XSD sheets only from the
// canonical sat/xsd/resources tree (getCfdiXsltPath/getCfdiXsdPath/xsltPath resolve
// them from dist/shared-data). Other copies under sat/ (e.g. sat/cfdi_4.0/xsd) are
// partial duplicates and stay out of the npm package.
const satResourcesRoot = resolve(sharedDataRoot, 'sat', 'xsd', 'resources') + sep;
const isRuntimeFile = (path) =>
  path.endsWith('.json') ||
  ((path.endsWith('.xslt') || path.endsWith('.xsd')) && path.startsWith(satResourcesRoot));

mkdirSync(destinationRoot, { recursive: true });
for (const source of runtimeSources) {
  cpSync(resolve(sharedDataRoot, source), resolve(destinationRoot, source), {
    recursive: true,
    filter: (path) => statSync(path).isDirectory() || isRuntimeFile(path),
  });
}
