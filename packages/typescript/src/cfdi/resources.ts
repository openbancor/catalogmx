/**
 * SAT CFDI resource helpers (XSD/XSLT paths)
 *
 * Las hojas XSLT y los XSD oficiales del SAT se publican dentro del paquete npm
 * (`dist/shared-data/sat/xsd/resources/www.sat.gob.mx/...`) con la misma
 * estructura que su URL oficial, así que un resolver puede mapear cada
 * `xsl:include` / `xs:import` remoto a la copia local sin usar la red.
 */

import { isNodeRuntime, resolveSharedDataPath } from '../utils/catalog-backend';

const RESOURCES_PREFIX = 'sat/xsd/resources';

/** Hoja de cadena original del comprobante, por versión de CFDI. */
export const CADENA_ORIGINAL_CFDI: Readonly<Record<string, string>> = Object.freeze({
  '4.0': 'www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt',
  '3.3': 'www.sat.gob.mx/sitio_internet/cfd/3/cadenaoriginal_3_3/cadenaoriginal_3_3.xslt',
});

/** Hoja de cadena original del Timbre Fiscal Digital, por versión del TFD. */
export const CADENA_ORIGINAL_TFD: Readonly<Record<string, string>> = Object.freeze({
  '1.1': 'www.sat.gob.mx/sitio_internet/cfd/TimbreFiscalDigital/cadenaoriginal_TFD_1_1.xslt',
  '1.0': 'www.sat.gob.mx/sitio_internet/timbrefiscaldigital/cadenaoriginal_TFD_1_0.xslt',
});

/**
 * Normaliza una referencia a un recurso oficial del SAT.
 *
 * Acepta la URL oficial (`http://www.sat.gob.mx/...`, con o sin esquema) o la
 * ruta relativa equivalente (`www.sat.gob.mx/...`). Rechaza rutas vacías o con
 * segmentos `.`/`..`/vacíos para que nunca se salga del directorio raíz.
 */
export function satResourceRelativePath(ref: string): string {
  const schemeIndex = ref.indexOf('://');
  const withoutScheme = schemeIndex >= 0 ? ref.slice(schemeIndex + 3) : ref;
  const relative = withoutScheme.replace(/^\/+/, '');
  const parts = relative.split('/');
  if (
    !relative ||
    relative.includes('\\') ||
    parts.some((part) => part === '' || part === '.' || part === '..')
  ) {
    throw new Error(`Ruta de recurso SAT inválida: ${JSON.stringify(ref)}`);
  }
  return relative;
}

/** Ruta (relativa a shared-data) del recurso SAT referido por URL o ruta relativa. */
export function satUrlToLocalPath(ref: string): string {
  return `${RESOURCES_PREFIX}/${satResourceRelativePath(ref)}`;
}

function resolveResource(ref: string): string {
  const relative = satUrlToLocalPath(ref);
  return isNodeRuntime() ? resolveSharedDataPath(relative) : relative;
}

export function getCfdiXsdPath(ref: string): string {
  return resolveResource(ref);
}

export function getCfdiXsltPath(ref: string): string {
  return resolveResource(ref);
}

/**
 * Directorio raíz de las hojas empaquetadas (contiene `www.sat.gob.mx/`).
 * Fuera de Node devuelve la ruta relativa a servir desde shared-data.
 */
export function xsltRoot(): string {
  return isNodeRuntime() ? resolveSharedDataPath(RESOURCES_PREFIX) : RESOURCES_PREFIX;
}

/**
 * Ruta local de una hoja XSLT oficial del SAT.
 *
 * `ref` puede ser la URL oficial o la ruta relativa equivalente. Lanza un error
 * si la ruta intenta salir del directorio raíz, si no es `.xslt`, o (en Node)
 * si la hoja no está empaquetada.
 */
export function xsltPath(ref: string): string {
  const relative = satResourceRelativePath(ref);
  if (!relative.endsWith('.xslt')) {
    throw new Error(`No es una hoja XSLT: ${JSON.stringify(ref)}`);
  }
  const path = resolveResource(relative);
  if (isNodeRuntime()) {
    const fs = require('fs') as typeof import('fs');
    if (!fs.existsSync(path)) {
      throw new Error(`XSLT oficial no empaquetado en catalogmx: ${relative}`);
    }
  }
  return path;
}

export async function loadResourceText(pathOrUrl: string): Promise<string> {
  if (isNodeRuntime()) {
    const fs = require('fs');
    return fs.readFileSync(pathOrUrl, 'utf-8') as string;
  }
  const response = await fetch(pathOrUrl);
  if (!response.ok) {
    throw new Error(`Failed to load resource: ${response.status} ${response.statusText}`);
  }
  return await response.text();
}
