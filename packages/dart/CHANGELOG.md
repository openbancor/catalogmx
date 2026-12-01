# Changelog

All notable changes to the Dart/Flutter version of catalogmx will be documented in this file.

## [0.10.0] - 2026-12-01

### Added
- `SatXslt`: the 72 official SAT XSLT stylesheets (CFDI 3.3/4.0 and TFD 1.0/1.1 cadena original plus complements) embedded in the package (`lib/src/cfdi/sat_xslt.generated.dart`, exact bytes), so they work on pure Dart, Flutter and web without `dart:io` or assets. API: `cadenaOriginalCfdi`, `cadenaOriginalTfd`, `paths`, `path(ref)`, `contains(ref)`, `load(ref)`, `loadBytes(ref)` and `resolveInclude(baseRef, href)`. `ref` accepts the official URL or the relative path and rejects `..`, `.`, empty segments and `\`. Pass `SatXslt.load(...)` to `CfdiValidation.generateCadenaOriginal`.

### Changed
- Version aligned to `0.10.0` across all packages; Python, TypeScript and Kotlin ship the same stylesheets with an equivalent API.

## [0.9.0] - 2026-11-08

### Changed
- Synchronized the package version for the catalogmx 0.9.0 multi-platform release.
- **Behaviour change:** `DataUpdaterConfig.autoUpdate` now defaults to `false` (offline by default); set `autoUpdate: true` to download dynamic Banxico data.

## [0.8.1] - 2026-11-08

### Changed
- Synchronized the package version for the catalogmx 0.8.1 multi-platform release.
- Includes the SPEI participant codes and the packaged offline Banxico bootstrap shared with the Python release.

## [0.8.0] - 2026-09-18

### Changed
- Synchronized the package version for the catalogmx 0.8.0 multi-platform release.
- Added the versioned recargos por mora catalog to the shared release contents.

## [0.7.0] - 2026-08-30

### Changed
- Synchronized fiscal catalog and IMSS release metadata across all supported runtimes.
- Migrated automated publishing to short-lived pub.dev OIDC credentials.

## [0.6.0] - 2026-03-05

### Changed
- Version sync with Python and TypeScript packages
- Browser compatibility improvements across the ecosystem

## [0.4.0] - 2024-11-20

### 🎉 MAJOR UPDATE - Full Catalog Parity Achieved!

This release achieves **100% catalog parity** with Python and TypeScript versions!

### Added - Catalogs (58+ total)

#### INEGI Catalogs (3)
- **InegMunicipios** - All 2,469 Mexican municipalities with complete INEGI data
- **InegLocalidades** - 300,000+ localities with GPS coordinates (lazy loading)
- Enhanced InegStates with improved lookup methods

#### SEPOMEX Catalog (1)
- **SepomexCodigosPostales** - 157,000+ Mexican postal codes with complete address data (lazy loading)

#### SAT CFDI 4.0 Catalogs (15)
- **SatFormaPago** - Payment methods (20+ records)
- **SatMetodoPago** - Payment method types (PUE, PPD, etc.)
- **SatUsoCFDI** - CFDI usage types (20+ records)
- **SatRegimenFiscal** - Tax regimes (20+ records)
- **SatMoneda** - Currencies (180+ records)
- **SatPais** - Countries (250+ records)
- **SatTasaOCuota** - Tax rates
- **SatTipoComprobante** - Receipt types (I, E, T, N, P)
- **SatExportacion** - Export types (4 records)
- **SatObjetoImpuesto** - Tax object types (4 records)
- **SatClaveProdServ** - Product/service codes (50,000+ records, lazy loading)
- **SatClaveUnidad** - Units of measure (600+ records)
- **SatTipoRelacion** - Relation types (7 records)
- **SatImpuesto** - Taxes (ISR, IVA, IEPS)
- **SatMeses** - Months (13 records)

#### SAT Carta Porte Catalogs (5)
- **SatAeropuertos** - Airports (76 records) with IATA/ICAO lookup
- **SatPuertosMaritimos** - Seaports (85 records)
- **SatCarreteras** - Highways (500+ records)
- **SatTipoEmbalaje** - Packaging types (50+ records)
- **SatTipoPermiso** - Permission types (30+ records)

#### Banxico Catalogs (5)
- **BanxicoBanks** - Banks (150+ records) with search
- **BanxicoInstituciones** - Financial institutions (200+ records)
- **BanxicoCodigosPlaza** - Plaza codes (2,500+ records)
- **BanxicoMonedas** - Currencies (180+ records)
- **BanxicoUDIs** - Historical UDI values

#### IFT Catalogs (2)
- **IftCodigosLada** - Area codes (700+ records) with city search
- **IftOperadoresMoviles** - Mobile operators (10+ records)

#### Mexico General Catalogs (4)
- **MexicoUMA** - Historical UMA values
- **MexicoSalariosMinimos** - Historical minimum wages
- **MexicoHoyNoCircula** - Vehicle verification schedule (CDMX)
- **MexicoPlacasFormatos** - License plate formats by state

### Added - Infrastructure
- **BaseCatalog** class with lazy loading and caching
- **CodeLookup** mixin for code-based catalog lookups
- **NameSearch** mixin for name-based catalog searches
- Memory management with `clearCache()` methods for large catalogs
- Asset loading strategy for Flutter apps

### Documentation
- **CATALOGS.md** - Complete catalog reference (58+ catalogs)
- Updated README with all catalog examples
- API documentation for all catalog classes

### Performance
- Lazy loading for large datasets (157K+ postal codes, 300K+ localities)
- In-memory caching for frequently accessed data
- Optimized lookup maps for O(1) access time

### Total Records
- **470,000+ total records** across all catalogs

## [0.5.1] - 2026-02-04

### Fixed
- Flutter plugin packaging with native MethodChannel registration
- iOS CFDI native handler for XSD validation and signing

## [0.5.0] - 2026-02-03

### Added
- SAT Contabilidad Electrónica (Anexo 24) código agrupador catalog (2024/2026 + diff)
- SQLite-backed catalog support for contabilidad electrónica tables
- Same data as Python/TypeScript versions
- Zero dependencies on external APIs (100% offline)

---

## [0.3.0] - 2024-11-20

### Added
- Initial release of catalogmx for Dart/Flutter
- RFC validator and generator (Persona Física and Persona Moral)
- CURP validator and generator with check digit validation
- CLABE validator and generator with checksum
- NSS validator and generator with modified Luhn algorithm
- INEGI States catalog with full Mexican states data
- Comprehensive unit tests for all validators
- Full documentation and examples
- Cross-platform support (Android, iOS, Web, Desktop)

### Features
- 100% null-safe implementation
- Identical API to Python and TypeScript versions
- Official validation algorithms
- Type-safe catalog access
- Lightweight with minimal dependencies (only `diacritic`)
- Offline-first operation

---

## Future Roadmap

### Planned for v0.5.0
- SQLite database support for ultra-large datasets
- Enhanced Flutter asset loading
- Performance benchmarks
- Additional helper methods for common queries
- Catalog data versioning and updates
