package com.openbancor.catalogmx.cfdi

import java.io.FileNotFoundException
import java.io.InputStream
import java.net.URL
import javax.xml.transform.stream.StreamSource

/**
 * Hojas XSLT oficiales del SAT empaquetadas en el JAR de catalogmx.
 *
 * Sirven para generar la cadena original de un CFDI (Anexo 20) y la del Timbre
 * Fiscal Digital sin depender de la red. Cada hoja vive en el classpath con la
 * misma estructura que su URL oficial
 * (`com/openbancor/catalogmx/sat/xslt/www.sat.gob.mx/sitio_internet/...`), así
 * que [source] devuelve un [StreamSource] cuyo `systemId` permite al procesador
 * XSLT resolver cada `xsl:include` relativo dentro del mismo JAR.
 *
 * La copia canónica vive en `packages/shared-data/sat/xsd/resources`; Gradle la
 * copia al JAR en `processResources` y la suite verifica que sea idéntica.
 */
object SatXslt {
    /** Prefijo de recursos del classpath que contiene `www.sat.gob.mx/`. */
    const val RESOURCE_ROOT = "com/openbancor/catalogmx/sat/xslt"

    /** Hoja de cadena original del comprobante, por versión de CFDI. */
    val CADENA_ORIGINAL_CFDI: Map<String, String> = mapOf(
        "4.0" to "www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
        "3.3" to "www.sat.gob.mx/sitio_internet/cfd/3/cadenaoriginal_3_3/cadenaoriginal_3_3.xslt",
    )

    /** Hoja de cadena original del Timbre Fiscal Digital, por versión del TFD. */
    val CADENA_ORIGINAL_TFD: Map<String, String> = mapOf(
        "1.1" to "www.sat.gob.mx/sitio_internet/cfd/TimbreFiscalDigital/cadenaoriginal_TFD_1_1.xslt",
        "1.0" to "www.sat.gob.mx/sitio_internet/timbrefiscaldigital/cadenaoriginal_TFD_1_0.xslt",
    )

    /**
     * Ruta relativa normalizada (`www.sat.gob.mx/...`) de una hoja oficial.
     *
     * [ref] puede ser la URL oficial (`http://www.sat.gob.mx/...xslt`, con o sin
     * esquema) o la ruta relativa equivalente. Lanza [IllegalArgumentException]
     * si la ruta está vacía, no es `.xslt` o intenta salir del directorio raíz,
     * y [FileNotFoundException] si la hoja no está empaquetada.
     */
    fun path(ref: String): String {
        val relative = normalize(ref)
        require(relative.endsWith(".xslt")) { "No es una hoja XSLT: \"$ref\"" }
        if (javaClass.classLoader.getResource("$RESOURCE_ROOT/$relative") == null) {
            throw FileNotFoundException("XSLT oficial no empaquetado en catalogmx: $relative")
        }
        return relative
    }

    /** `true` si la hoja referida (URL o ruta relativa válida) está empaquetada. */
    fun contains(ref: String): Boolean =
        try {
            path(ref)
            true
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: FileNotFoundException) {
            false
        }

    /** URL de classpath (`jar:` o `file:`) de la hoja. */
    fun url(ref: String): URL = requireNotNull(javaClass.classLoader.getResource("$RESOURCE_ROOT/${path(ref)}"))

    /** Flujo con los bytes exactos de la hoja; el llamador debe cerrarlo. */
    fun openStream(ref: String): InputStream = url(ref).openStream()

    /** Bytes exactos de la hoja (idénticos al archivo oficial, BOM incluido). */
    fun loadBytes(ref: String): ByteArray = openStream(ref).use { it.readBytes() }

    /** Texto UTF-8 de la hoja, sin BOM inicial. */
    fun load(ref: String): String = loadBytes(ref).toString(Charsets.UTF_8).removePrefix("﻿")

    /**
     * [StreamSource] listo para `TransformerFactory.newTransformer`, con `systemId`
     * apuntando al recurso para que los `xsl:include` relativos resuelvan en el JAR.
     */
    fun source(ref: String): StreamSource = url(ref).let { StreamSource(it.openStream(), it.toExternalForm()) }

    private fun normalize(ref: String): String {
        val schemeIndex = ref.indexOf("://")
        val relative = (if (schemeIndex >= 0) ref.substring(schemeIndex + 3) else ref).trimStart('/')
        val parts = relative.split('/')
        require(
            relative.isNotEmpty() && '\\' !in relative && parts.none { it.isEmpty() || it == "." || it == ".." },
        ) { "Ruta de recurso SAT inválida: \"$ref\"" }
        return relative
    }
}
