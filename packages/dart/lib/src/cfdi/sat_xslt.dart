/// Hojas XSLT oficiales del SAT empaquetadas con catalogmx.
///
/// Sirven para generar la cadena original de un CFDI (Anexo 20) y la del
/// Timbre Fiscal Digital sin depender de la red. Cada hoja se identifica por
/// la misma ruta que su URL oficial (`www.sat.gob.mx/sitio_internet/...`), así
/// que un resolver XSLT puede mapear cada `xsl:include` remoto a la copia
/// empaquetada con [SatXslt.resolveInclude] y [SatXslt.load].
///
/// Las hojas van embebidas en código Dart (sin `dart:io` ni assets), por lo
/// que funcionan igual en Dart puro, Flutter (móvil/escritorio) y web. La
/// copia canónica vive en `packages/shared-data/sat/xsd/resources`; la
/// embebida se genera con `scripts/sync_sat_xslt.py` y la suite verifica que
/// sea idéntica.
library;

import 'dart:convert';
import 'dart:typed_data';

import 'sat_xslt.generated.dart';

class SatXslt {
  SatXslt._();

  /// Hoja de cadena original del comprobante, por versión de CFDI.
  static const Map<String, String> cadenaOriginalCfdi = {
    '4.0':
        'www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt',
    '3.3':
        'www.sat.gob.mx/sitio_internet/cfd/3/cadenaoriginal_3_3/cadenaoriginal_3_3.xslt',
  };

  /// Hoja de cadena original del Timbre Fiscal Digital, por versión del TFD.
  static const Map<String, String> cadenaOriginalTfd = {
    '1.1':
        'www.sat.gob.mx/sitio_internet/cfd/TimbreFiscalDigital/cadenaoriginal_TFD_1_1.xslt',
    '1.0':
        'www.sat.gob.mx/sitio_internet/timbrefiscaldigital/cadenaoriginal_TFD_1_0.xslt',
  };

  /// Rutas relativas (`www.sat.gob.mx/...`) de todas las hojas empaquetadas.
  static List<String> get paths =>
      List.unmodifiable(satXsltBase64.keys.toList()..sort());

  /// Ruta relativa normalizada de una hoja oficial.
  ///
  /// [ref] puede ser la URL oficial (`http://www.sat.gob.mx/...xslt`, con o sin
  /// esquema) o la ruta relativa equivalente. Lanza [ArgumentError] si la ruta
  /// está vacía o intenta salir del directorio raíz (`.`, `..`, segmentos
  /// vacíos o `\`), y [StateError] si la hoja no está empaquetada.
  static String path(String ref) {
    final relative = _normalize(ref);
    if (!relative.endsWith('.xslt')) {
      throw ArgumentError.value(ref, 'ref', 'No es una hoja XSLT');
    }
    if (!satXsltBase64.containsKey(relative)) {
      throw StateError('XSLT oficial no empaquetado en catalogmx: $relative');
    }
    return relative;
  }

  /// `true` si la hoja referida (URL o ruta relativa válida) está empaquetada.
  static bool contains(String ref) {
    try {
      path(ref);
      return true;
    } on ArgumentError {
      return false;
    } on StateError {
      return false;
    }
  }

  /// Bytes exactos de la hoja (idénticos al archivo oficial, BOM incluido).
  static Uint8List loadBytes(String ref) =>
      base64Decode(satXsltBase64[path(ref)]!);

  /// Texto UTF-8 de la hoja, sin BOM inicial.
  static String load(String ref) {
    final text = utf8.decode(loadBytes(ref));
    return text.startsWith('﻿') ? text.substring(1) : text;
  }

  /// Resuelve el `href` de un `xsl:include`/`xsl:import` relativo a la hoja
  /// [baseRef] y devuelve la ruta empaquetada. Acepta también `href` absolutos
  /// (`http://www.sat.gob.mx/...`).
  static String resolveInclude(String baseRef, String href) {
    if (href.contains('://')) return path(href);
    final base = path(baseRef).split('/')..removeLast();
    if (href.isEmpty || href.startsWith('/') || href.contains('\\')) {
      throw ArgumentError.value(href, 'href', 'Ruta de recurso SAT inválida');
    }
    for (final part in href.split('/')) {
      if (part == '..') {
        // Nunca se sube por encima del host (`www.sat.gob.mx`).
        if (base.length <= 1) {
          throw ArgumentError.value(
              href, 'href', 'Ruta de recurso SAT inválida');
        }
        base.removeLast();
      } else if (part.isEmpty || part == '.') {
        throw ArgumentError.value(href, 'href', 'Ruta de recurso SAT inválida');
      } else {
        base.add(part);
      }
    }
    return path(base.join('/'));
  }

  static String _normalize(String ref) {
    final schemeIndex = ref.indexOf('://');
    var relative = schemeIndex >= 0 ? ref.substring(schemeIndex + 3) : ref;
    relative = relative.replaceFirst(RegExp(r'^/+'), '');
    final parts = relative.split('/');
    if (relative.isEmpty ||
        relative.contains('\\') ||
        parts.any((part) => part.isEmpty || part == '.' || part == '..')) {
      throw ArgumentError.value(ref, 'ref', 'Ruta de recurso SAT inválida');
    }
    return relative;
  }
}
