// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.apis.ReverseApi245Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase245Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version245() {
        assertEquals("1.14.15-fase251", VersionActual.NOMBRE)
        assertEquals(252, VersionActual.CODIGO)
    }

    @Test fun alcanceAutorizado245() {
        assertTrue(ReverseApi245Core.dentroDeAlcance245(
            "https://api.misitio.com/v1/datos",
            setOf("misitio.com")))
        assertFalse(ReverseApi245Core.dentroDeAlcance245(
            "https://otro.com/v1/datos", setOf("misitio.com")))
        assertFalse(ReverseApi245Core.dentroDeAlcance245(
            "file:///etc/passwd", setOf("misitio.com")))
    }

    @Test fun endpointsHarClienteCollector245() {
        val capturas = listOf(
            ReverseApi245Core.Captura245(
                "GET", "https://misitio.com/api/precios/123?simbolo=BTC&token=secreto",
                mapOf("Authorization" to "Bearer secreto"),
                200, "application/json", "{\"precio\":1}", 1000L),
            ReverseApi245Core.Captura245(
                "GET", "https://misitio.com/api/precios/456?simbolo=ETH",
                emptyMap(), 200, "application/json",
                "{\"precio\":2}", 2000L))
        val eps = ReverseApi245Core.endpoints245(capturas)
        assertEquals(1, eps.size)
        assertEquals("misitio.com/api/precios/{id}",
            eps[0].plantilla)
        assertEquals(2, eps[0].veces)
        val har = ReverseApi245Core.har245(capturas, "precios")
        assertTrue(har.contains("\"version\":\"1.2\""))
        assertFalse(har.contains("secreto"))
        assertTrue(har.contains("OCULTO"))
        val cliente = ReverseApi245Core.clienteKotlin245(
            eps, "misitio.com")
        assertTrue(cliente.contains("suspend fun getApiPrecios"))
        assertTrue(cliente.contains("credencial: String?"))
        assertFalse(cliente.contains("secreto"))
        assertTrue(ReverseApi245Core.collectorJson245(capturas)
            .contains("\"precio\":1"))
        assertTrue(ReverseApi245Core.collectorCsv245(capturas)
            .startsWith("metodo,url,estado,tipo,cuerpo"))
    }

    @Test fun uiYAcercaDe245() {
        val ui = fuente("src/main/java/com/dujani/fenxi/" +
            "apis/ReverseApi245Ui.kt")
        listOf("CAPTURA MANUAL", "CAPTURA POR AGENTE",
            "shouldInterceptRequest", "GUARDAR HAR LOCAL",
            "GENERAR CLIENTE KOTLIN", "GUARDAR CONEXION",
            "COLLECTOR JSON", "COLLECTOR CSV", "PURGE",
            "APROBACION HUMANA", "BovedaProveedores",
            "DESCUBRIR API").forEach {
            assertTrue(it, ui.contains(it)) }
        val acerca = fuente("src/main/java/com/dujani/fenxi/" +
            "ajustes/AcercaDe.kt")
        assertTrue(acerca.contains("kalil0321/reverse-api-engineer"))
        assertTrue(acerca.contains("Copyright (c) 2025 kalil0321"))
        val sec = fuente("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasSecundarias.kt")
        assertTrue(sec.contains("\"058\""))
        assertTrue(ReverseApi245Core.apartadosConApi245
            .containsKey("058"))
        assertTrue(ReverseApi245Core.limites245.any {
            it.contains("otras aplicaciones") })
    }
}
