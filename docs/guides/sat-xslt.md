# Hojas XSLT oficiales del SAT (cadena original)

Desde 0.10.0 los cuatro paquetes incluyen las 72 hojas XSLT oficiales del SAT
(cadena original de CFDI 3.3/4.0, TFD 1.0/1.1 y complementos). Cada hoja conserva
la ruta de su URL oficial (`www.sat.gob.mx/sitio_internet/...`), así que los
`xsl:include` relativos de la hoja 4.0 resuelven contra la copia local sin red.

La copia canónica vive en `packages/shared-data/sat/xsd/resources`.
`scripts/sync_sat_xslt.py` regenera las copias de Python y Dart (`--check` en CI);
TypeScript las copia a `dist/` al compilar y Kotlin al JAR en `processResources`.

Todas las APIs aceptan la URL oficial (`http://www.sat.gob.mx/...xslt`, con o sin
esquema) o la ruta relativa (`www.sat.gob.mx/...`) y rechazan rutas vacías o con
`..`, `.`, segmentos vacíos o `\`.

| | Python | TypeScript | Dart/Flutter | Kotlin |
|---|---|---|---|---|
| Constantes | `CADENA_ORIGINAL_CFDI`, `CADENA_ORIGINAL_TFD` | `CADENA_ORIGINAL_CFDI`, `CADENA_ORIGINAL_TFD` | `SatXslt.cadenaOriginalCfdi`, `SatXslt.cadenaOriginalTfd` | `SatXslt.CADENA_ORIGINAL_CFDI`, `SatXslt.CADENA_ORIGINAL_TFD` |
| Ruta local | `xslt_path(ref)` → `Path` | `xsltPath(ref)` → ruta en `node_modules` | `SatXslt.path(ref)` → ruta relativa | `SatXslt.url(ref)` → URL del classpath |
| Raíz | `xslt_root()` | `xsltRoot()` | `SatXslt.paths` | `SatXslt.RESOURCE_ROOT` |
| Contenido | `xslt_path(ref).read_bytes()` | `loadResourceText(xsltPath(ref))` | `SatXslt.load(ref)` / `loadBytes(ref)` | `SatXslt.load(ref)` / `loadBytes(ref)` / `openStream(ref)` |

## Python (lxml)

```python
from lxml import etree
from catalogmx.sat_xslt import CADENA_ORIGINAL_CFDI, xslt_path

transform = etree.XSLT(etree.parse(str(xslt_path(CADENA_ORIGINAL_CFDI["4.0"]))))
cadena = str(transform(etree.parse("factura.xml")))
```

## TypeScript (Node)

```ts
import { CADENA_ORIGINAL_CFDI, xsltPath } from 'catalogmx/cfdi';

const sheet = xsltPath(CADENA_ORIGINAL_CFDI['4.0']); // .../node_modules/catalogmx/dist/shared-data/...
// Pásala a tu procesador XSLT (p. ej. xsltproc o saxon-js) como archivo.
```

## Dart / Flutter

Las hojas están embebidas en código Dart: funcionan en Dart puro, Flutter y web.

```dart
final xslt = SatXslt.load(SatXslt.cadenaOriginalCfdi['4.0']!);
final cadena = CfdiValidation.generateCadenaOriginal(xml, xslt,
    transformer: miTransformadorNativo);
// Para los xsl:include: SatXslt.resolveInclude(hojaBase, href) + SatXslt.load(...)
```

## Kotlin / JVM

```kotlin
val transformer = TransformerFactory.newInstance()
    .newTransformer(SatXslt.source(SatXslt.CADENA_ORIGINAL_CFDI.getValue("4.0")))
val out = StringWriter()
transformer.transform(StreamSource(File("factura.xml")), StreamResult(out))
val cadena = out.toString().trim()
```
