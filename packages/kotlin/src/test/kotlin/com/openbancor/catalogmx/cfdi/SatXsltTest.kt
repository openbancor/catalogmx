package com.openbancor.catalogmx.cfdi

import java.io.File
import java.io.FileNotFoundException
import java.io.StringReader
import java.io.StringWriter
import javax.xml.transform.TransformerFactory
import javax.xml.transform.stream.StreamResult
import javax.xml.transform.stream.StreamSource
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

class SatXsltTest {
    private val cfdi40 = "www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt"

    private val sharedResources = File(
        System.getProperty("catalogmx.sharedResources") ?: "../shared-data/sat/xsd/resources",
    )

    private fun canonicalSheets(): Map<String, File> =
        sharedResources.walkTopDown()
            .filter { it.isFile && it.name.endsWith(".xslt") }
            .associateBy { it.relativeTo(sharedResources).invariantSeparatorsPath }

    @Test
    fun `packaged sheets are byte-identical to shared-data`() {
        val canonical = canonicalSheets()
        assertEquals(72, canonical.size)
        for ((relative, file) in canonical) {
            assertArrayEquals(file.readBytes(), SatXslt.loadBytes(relative), relative)
        }
    }

    @Test
    fun `declares cadena original sheets for CFDI and TFD`() {
        assertEquals(setOf("4.0", "3.3"), SatXslt.CADENA_ORIGINAL_CFDI.keys)
        assertEquals(setOf("1.1", "1.0"), SatXslt.CADENA_ORIGINAL_TFD.keys)
        for (ref in SatXslt.CADENA_ORIGINAL_CFDI.values + SatXslt.CADENA_ORIGINAL_TFD.values) {
            assertTrue(SatXslt.load(ref).contains("xsl:stylesheet"), ref)
        }
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "http://www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
            "https://www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
            "/www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
            "www.sat.gob.mx/sitio_internet/cfd/4/cadenaoriginal_4_0/cadenaoriginal_4_0.xslt",
        ],
    )
    fun `accepts official URL or relative path`(ref: String) {
        assertEquals(cfdi40, SatXslt.path(ref))
        assertTrue(SatXslt.contains(ref))
        assertTrue(SatXslt.url(ref).toExternalForm().endsWith("${SatXslt.RESOURCE_ROOT}/$cfdi40"))
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "",
            "http://",
            "/",
            "../etc/passwd",
            "www.sat.gob.mx/../../secret.xslt",
            "www.sat.gob.mx/./cfd/x.xslt",
            "www.sat.gob.mx//cfd/x.xslt",
            "www.sat.gob.mx\\cfd\\x.xslt",
            "www.sat.gob.mx/sitio_internet/cfd/4/cfdv40.xsd",
        ],
    )
    fun `rejects invalid or traversing references`(ref: String) {
        assertThrows<IllegalArgumentException> { SatXslt.path(ref) }
        assertFalse(SatXslt.contains(ref))
    }

    @Test
    fun `missing sheet throws FileNotFoundException`() {
        assertThrows<FileNotFoundException> { SatXslt.load("www.sat.gob.mx/no/existe.xslt") }
        assertFalse(SatXslt.contains("www.sat.gob.mx/no/existe.xslt"))
    }

    @Test
    fun `load strips the UTF-8 BOM while loadBytes keeps it`() {
        val withBom = "www.sat.gob.mx/sitio_internet/cfd/nomina/nomina12.xslt"
        assertArrayEquals(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()), SatXslt.loadBytes(withBom).copyOf(3))
        assertTrue(SatXslt.load(withBom).startsWith("<?xml"))
    }

    @Test
    fun `TFD 1_1 cadena original is generated offline from the packaged sheet`() {
        val tfd = """
            <tfd:TimbreFiscalDigital xmlns:tfd="http://www.sat.gob.mx/TimbreFiscalDigital"
              Version="1.1" UUID="6F8C4D1E-0000-4000-8000-000000000001"
              FechaTimbrado="2026-01-01T00:00:00" RfcProvCertif="SAT970701NN3"
              SelloCFD="abc" NoCertificadoSAT="00001000000500000000"/>
        """.trimIndent()
        val transformer = TransformerFactory.newInstance()
            .newTransformer(SatXslt.source(SatXslt.CADENA_ORIGINAL_TFD.getValue("1.1")))
        val out = StringWriter()
        transformer.transform(StreamSource(StringReader(tfd)), StreamResult(out))
        assertEquals(
            "||1.1|6F8C4D1E-0000-4000-8000-000000000001|2026-01-01T00:00:00|SAT970701NN3|abc|00001000000500000000||",
            out.toString().trim(),
        )
    }

    @Test
    fun `CFDI 4_0 sheet resolves its includes inside the JAR`() {
        val cfdi = """
            <cfdi:Comprobante xmlns:cfdi="http://www.sat.gob.mx/cfd/4" Version="4.0" Fecha="2026-01-01T00:00:00"
              SubTotal="100" Moneda="MXN" Total="116" TipoDeComprobante="I" Exportacion="01" LugarExpedicion="01000">
              <cfdi:Emisor Rfc="EKU9003173C9" Nombre="ESCUELA KEMPER URGATE" RegimenFiscal="601"/>
            </cfdi:Comprobante>
        """.trimIndent()
        val transformer = TransformerFactory.newInstance()
            .newTransformer(SatXslt.source(SatXslt.CADENA_ORIGINAL_CFDI.getValue("4.0")))
        val out = StringWriter()
        transformer.transform(StreamSource(StringReader(cfdi)), StreamResult(out))
        val cadena = out.toString().trim()
        assertTrue(cadena.startsWith("||4.0|"), cadena)
        assertTrue(cadena.contains("|EKU9003173C9|ESCUELA KEMPER URGATE|601|"), cadena)
    }
}
