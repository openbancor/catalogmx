/**
 * Hojas XSLT oficiales del SAT (cadena original CFDI y TFD) publicadas con el paquete npm.
 */

import { readFileSync, readdirSync, statSync } from 'fs';
import { join, resolve } from 'path';

import {
  CADENA_ORIGINAL_CFDI,
  CADENA_ORIGINAL_TFD,
  getCfdiXsdPath,
  getCfdiXsltPath,
  satResourceRelativePath,
  satUrlToLocalPath,
  xsltPath,
  xsltRoot,
} from '../src/cfdi/resources';

const SHARED_RESOURCES = resolve(__dirname, '../../shared-data/sat/xsd/resources');
const CFDI_40 = 'www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt';

function walk(dir: string): string[] {
  return readdirSync(dir).flatMap((name) => {
    const full = join(dir, name);
    return statSync(full).isDirectory() ? walk(full) : [full];
  });
}

describe('SAT XSLT resources', () => {
  it('declares the cadena original sheets for CFDI 4.0/3.3 and TFD 1.1/1.0', () => {
    expect(Object.keys(CADENA_ORIGINAL_CFDI).sort()).toEqual(['3.3', '4.0']);
    expect(Object.keys(CADENA_ORIGINAL_TFD).sort()).toEqual(['1.0', '1.1']);
    expect(Object.isFrozen(CADENA_ORIGINAL_CFDI)).toBe(true);
    for (const ref of [
      ...Object.values(CADENA_ORIGINAL_CFDI),
      ...Object.values(CADENA_ORIGINAL_TFD),
    ]) {
      expect(readFileSync(xsltPath(ref), 'utf-8')).toContain('xsl:stylesheet');
    }
  });

  it.each([`http://${CFDI_40}`, `https://${CFDI_40}`, `/${CFDI_40}`, CFDI_40])(
    'accepts official URL or relative path %s',
    (ref) => {
      expect(satResourceRelativePath(ref)).toBe(CFDI_40);
      expect(xsltPath(ref)).toBe(resolve(xsltRoot(), CFDI_40));
      expect(getCfdiXsltPath(ref)).toBe(xsltPath(ref));
    }
  );

  it.each([
    '',
    'http://',
    '/',
    '../etc/passwd',
    'www.sat.gob.mx/../../secret.xslt',
    'www.sat.gob.mx/./cfd/x.xslt',
    'www.sat.gob.mx//cfd/x.xslt',
    'www.sat.gob.mx\\cfd\\x.xslt',
  ])('rejects invalid or traversing reference %j', (ref) => {
    expect(() => xsltPath(ref)).toThrow('Ruta de recurso SAT inválida');
    expect(() => satUrlToLocalPath(ref)).toThrow('Ruta de recurso SAT inválida');
  });

  it('rejects non-XSLT resources and missing sheets', () => {
    expect(() => xsltPath('www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd')).toThrow(
      'No es una hoja XSLT'
    );
    expect(() => xsltPath('www.sat.gob.mx/no/existe.xslt')).toThrow(
      'XSLT oficial no empaquetado en catalogmx: www.sat.gob.mx/no/existe.xslt'
    );
  });

  it('resolves XSD resources from the same tree', () => {
    const xsd = getCfdiXsdPath('http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd');
    expect(readFileSync(xsd, 'utf-8')).toContain('xs:schema');
  });

  it('resolves every relative xsl:include of the CFDI 4.0 sheet locally', () => {
    const sheet = xsltPath(CADENA_ORIGINAL_CFDI['4.0']);
    const includes = [...readFileSync(sheet, 'utf-8').matchAll(/<xsl:include href="([^"]+)"/g)];
    expect(includes.length).toBeGreaterThan(10);
    for (const [, href] of includes) {
      expect(statSync(resolve(sheet, '..', href)).isFile()).toBe(true);
    }
  });

  it('build copies every shared-data .xslt and .xsd into dist', () => {
    const script = readFileSync(resolve(__dirname, '../scripts/copy-shared-data.mjs'), 'utf-8');
    expect(script).toContain("'.xslt'");
    expect(script).toContain("'.xsd'");
    expect(script).toMatch(/runtimeSources = \[[^\]]*'sat'/);
    expect(walk(SHARED_RESOURCES).filter((p) => p.endsWith('.xslt'))).toHaveLength(72);
  });

  it('returns shared-data relative paths outside Node', () => {
    const original = process.versions;
    Object.defineProperty(process, 'versions', { value: {}, configurable: true });
    try {
      expect(xsltRoot()).toBe('sat/xsd/resources');
      expect(xsltPath(`http://${CFDI_40}`)).toBe(`sat/xsd/resources/${CFDI_40}`);
      expect(getCfdiXsdPath('http://www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd')).toBe(
        'sat/xsd/resources/www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd'
      );
    } finally {
      Object.defineProperty(process, 'versions', { value: original, configurable: true });
    }
  });
});
