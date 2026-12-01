
Changelog
=========

.. note:: 0.9.0 changes the default data mode to ``offline`` (``CATALOGMX_DATA_MODE=fetch-missing`` restores the previous behaviour); see CHANGELOG.md.

0.10.0 (2026-12-01)
-----------------------------------------

* Ship the 72 official SAT XSLT stylesheets (CFDI 3.3/4.0 and TFD 1.0/1.1 cadena
  original plus complements) in every package, with an equivalent API:
  Python ``catalogmx.sat_xslt``; TypeScript ``xsltPath``/``CADENA_ORIGINAL_*`` (the
  npm package now also ships the SAT ``.xsd`` files); Dart/Flutter ``SatXslt``
  (embedded, works on web); Kotlin ``SatXslt`` (JAR resources).
* ``scripts/sync_sat_xslt.py`` keeps the Python and Dart copies identical to shared-data.
* CI: authenticate dataset release-metadata lookups with ``CATALOGMX_GITHUB_TOKEN``
  and add a Maven Central fallback for Gradle plugins.

0.9.0 (2026-11-08)
-----------------------------------------

* Default data mode is now ``offline``; set ``CATALOGMX_DATA_MODE=fetch-missing`` to download missing datasets. ``CATALOGMX_AUTO_UPDATE`` defaults to ``false``.

0.8.1 (2026-11-08)
-----------------------------------------

* Package an offline ``banxico.reference`` bootstrap (``data/bootstrap/banxico/banks.json``,
  ``kind=directory``) and add ``BankCatalog.reload()``.
* Include the 5-digit SPEI participant codes and historical-bank status.

0.8.0 (2026-09-18)
-----------------------------------------

* Add versioned effective monthly federal tax late-payment surcharge rates for
  2024–2026 with official normative provenance.
* Keep LIF base rates, effective mora rates, and installment-rate exclusions
  semantically separate across the catalog API and documentation.
* Synchronize package versions across Python, TypeScript, Dart, and Kotlin
  release artifacts.

0.7.0 (2026-08-30)
-----------------------------------------

* Require the last registered monthly SBC when calculating Modalidad 40.
* Select IMSS minimum-wage and CEAV rules by exercise, effective date, and
  ``general`` or ``frontera`` wage zone.
* Mark Modalidad 10 as ``legacy_unverified`` and keep it disabled in the public
  calculator pending its source audit.
* Package runtime JSON catalogs for Node consumers and provide an explicit
  small-catalog preload for browser and Cloudflare Worker consumers.
* Add a distinct Worker-safe CFDI Nómina profile for the SAT-mandated
  ``84111505`` product/service key without presenting the full catalog as loaded.
* Publish equivalent fiscal-manifest accessors in Python and TypeScript.
* Ship the immutable CFDI product/service database in Python distributions and
  preserve immutable catalog results across Python and TypeScript runtimes.
* Return an explicit catalog version on every Worker JSON response so payroll
  and CRM clients can reject unversioned catalog data.
* Publish through short-lived OIDC credentials for PyPI, npm, and pub.dev, and
  through the Sonatype Central Portal for Maven.

0.2.0 (2016-10-02)
-----------------------------------------

* First release on PyPI.
