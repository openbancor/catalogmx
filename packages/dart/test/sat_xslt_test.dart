import 'dart:io';

import 'package:catalogmx/catalogmx.dart';
import 'package:test/test.dart';
import 'package:xml/xml.dart';

const _cfdi40 =
    'www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt';

final _sharedResources = Directory('../shared-data/sat/xsd/resources');

Map<String, List<int>> _canonicalSheets() {
  final root = _sharedResources.absolute.path;
  return {
    for (final file in _sharedResources
        .listSync(recursive: true)
        .whereType<File>()
        .where((f) => f.path.endsWith('.xslt')))
      file.absolute.path
          .substring(root.length + 1)
          .replaceAll(Platform.pathSeparator, '/'): file.readAsBytesSync(),
  };
}

void main() {
  group('SatXslt', () {
    test('embedded sheets are byte-identical to shared-data', () {
      final canonical = _canonicalSheets();
      expect(canonical, hasLength(72));
      expect(SatXslt.paths, unorderedEquals(canonical.keys));
      for (final entry in canonical.entries) {
        expect(SatXslt.loadBytes(entry.key), entry.value, reason: entry.key);
      }
    });

    test('declares cadena original sheets for CFDI and TFD', () {
      expect(SatXslt.cadenaOriginalCfdi.keys, unorderedEquals(['4.0', '3.3']));
      expect(SatXslt.cadenaOriginalTfd.keys, unorderedEquals(['1.1', '1.0']));
      for (final ref in [
        ...SatXslt.cadenaOriginalCfdi.values,
        ...SatXslt.cadenaOriginalTfd.values,
      ]) {
        final doc = XmlDocument.parse(SatXslt.load(ref));
        expect(doc.rootElement.name.local, 'stylesheet');
      }
    });

    for (final ref in [
      'http://$_cfdi40',
      'https://$_cfdi40',
      '/$_cfdi40',
      _cfdi40,
    ]) {
      test('accepts official URL or relative path $ref', () {
        expect(SatXslt.path(ref), _cfdi40);
        expect(SatXslt.contains(ref), isTrue);
      });
    }

    for (final ref in [
      '',
      'http://',
      '/',
      '../etc/passwd',
      'www.sat.gob.mx/../../secret.xslt',
      'www.sat.gob.mx/./cfd/x.xslt',
      'www.sat.gob.mx//cfd/x.xslt',
      r'www.sat.gob.mx\cfd\x.xslt',
      'www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd',
    ]) {
      test('rejects invalid reference "$ref"', () {
        expect(() => SatXslt.path(ref), throwsArgumentError);
        expect(SatXslt.contains(ref), isFalse);
      });
    }

    test('missing sheet throws StateError', () {
      expect(
        () => SatXslt.load('www.sat.gob.mx/no/existe.xslt'),
        throwsA(isA<StateError>()),
      );
      expect(SatXslt.contains('www.sat.gob.mx/no/existe.xslt'), isFalse);
    });

    test('load strips the UTF-8 BOM while loadBytes keeps it', () {
      const withBom = 'www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xslt';
      expect(SatXslt.loadBytes(withBom).take(3), [0xEF, 0xBB, 0xBF]);
      expect(SatXslt.load(withBom).startsWith('﻿'), isFalse);
      expect(SatXslt.load(withBom), startsWith('<?xml'));
    });

    test('every xsl:include of the CFDI 4.0 sheet resolves to a packaged sheet',
        () {
      final doc = XmlDocument.parse(SatXslt.load(_cfdi40));
      final hrefs = doc
          .findAllElements('include',
              namespace: 'http://www.w3.org/1999/XSL/Transform')
          .map((e) => e.getAttribute('href')!)
          .toList();
      expect(hrefs.length, greaterThan(10));
      for (final href in hrefs) {
        expect(SatXslt.load(SatXslt.resolveInclude(_cfdi40, href)),
            contains('xsl:'));
      }
      expect(
        SatXslt.resolveInclude(
            _cfdi40, '../../2/cadenaoriginal_2_0/utilerias.xslt'),
        'www.sat.gob.mx/sitio_internet/cfd/2/cadenaoriginal_2_0/utilerias.xslt',
      );
      expect(
        SatXslt.resolveInclude(_cfdi40,
            'http://www.sat.gob.mx/sitio_internet/cfd/donat/donat11.xslt'),
        'www.sat.gob.mx/sitio_internet/cfd/donat/donat11.xslt',
      );
    });

    test('resolveInclude rejects escaping or malformed hrefs', () {
      for (final href in [
        '',
        '/abs.xslt',
        r'..\x.xslt',
        './x.xslt',
        'a//b.xslt',
        '../../../../../x.xslt',
      ]) {
        expect(() => SatXslt.resolveInclude(_cfdi40, href), throwsArgumentError,
            reason: href);
      }
    });

    test('works with CfdiValidation.generateCadenaOriginal', () {
      final result = CfdiValidation.generateCadenaOriginal(
        '<cfdi:Comprobante xmlns:cfdi="http://www.sat.gob.mx/cfd/4"/>',
        SatXslt.load(SatXslt.cadenaOriginalCfdi['4.0']!),
        transformer: (xml, xslt) =>
            xslt.contains('cadenaoriginal') || xslt.contains('xsl:')
                ? '||'
                : '',
      );
      expect(result.cadena, '||');
    });
  });
}
