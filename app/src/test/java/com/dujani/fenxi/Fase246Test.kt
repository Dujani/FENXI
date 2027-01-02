// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.apis.ApisFaltantes246Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase246Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version246() {
        assertEquals("1.14.17-fase253", VersionActual.NOMBRE)
        assertEquals(254, VersionActual.CODIGO)
    }

    @Test fun anomaliasIgualRadar246() {
        val principales = fuente("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
        // Radar en vivo y Anomalias pantalla completa.
        assertEquals(2, Regex("completo226 = true")
            .findAll(principales).count())
        assertTrue(principales.contains("DETECCIÓN EN VIVO"))
        assertTrue(principales.contains("CREAR ALERTA DE ANOMALÍA"))
        val icono = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/IconoOficialUi.kt")
        assertTrue(icono.contains(
            "minOf(tamPedido, TAMANO_ICONO_MERCADO103)"))
        val primitivas = fuente("src/main/java/com/dujani/" +
            "fenxi/diseno/PrimitivasPantallasUi.kt")
        assertTrue(primitivas.contains("acumulado73 >= 0.033f"))
    }

    @Test fun proveedoresBallenas246() {
        val lista = ApisFaltantes246Core
            .proveedoresBallenas246
        assertEquals(19, lista.size)
        val publicas = lista.filter {
            it.estado == ApisFaltantes246Core.EstadoApi246
                .PUBLICA_SIN_CLAVE }
        assertEquals(listOf("blockchair", "blockchaincom",
            "blockstream"), publicas.map { it.id })
        assertTrue(publicas.all {
            it.endpointPublico.startsWith("https://") })
        assertEquals(ApisFaltantes246Core.EstadoApi246
            .SIN_API_PUBLICA,
            ApisFaltantes246Core.proveedor246("lookonchain")
                ?.estado)
        // Sin claves: faltan 16 (19 - 3 publicas).
        val faltan = ApisFaltantes246Core
            .detectarBallenas246(emptySet())
        assertEquals(16, faltan.size)
        assertTrue(faltan.all {
            it.motivoExacto.isNotBlank() })
        // Con clave guardada deja de ser faltante.
        val conArkham = ApisFaltantes246Core
            .detectarBallenas246(setOf("arkham"))
        assertEquals(15, conArkham.size)
        assertFalse(conArkham.any { it.id == "arkham" })
        // Lookonchain: accion Descubrir API autorizado.
        assertEquals(ApisFaltantes246Core.AccionApi246
            .DESCUBRIR_API_SITIO_AUTORIZADO,
            faltan.first { it.id == "lookonchain" }.accion)
    }

    @Test fun motorAutomaticoCatalogo246() {
        val catalogo = listOf(
            listOf("kraken", "Kraken", "Precios", "false",
                "https://docs.kraken.com"),
            listOf("arkham", "Arkham", "Ballenas", "true",
                "https://arkm.com"),
            listOf("nansen", "Nansen", "Ballenas", "true",
                "https://nansen.ai"))
        val faltan = ApisFaltantes246Core
            .escanearCatalogo246(catalogo, setOf("nansen"))
        assertEquals(1, faltan.size)
        assertEquals("arkham", faltan[0].id)
        assertTrue(faltan[0].motivoExacto
            .contains("FALTA TU CLAVE API"))
        val ui = fuente("src/main/java/com/dujani/" +
            "fenxi/apis/ApisFaltantes246Ui.kt")
        listOf("MOTOR AUTOMÁTICO", "DESCUBRIR API",
            "BovedaProveedores.tiene",
            "OrigenReverse245.objetivo").forEach {
            assertTrue(it, ui.contains(it)) }
        assertTrue(ApisFaltantes246Core.limites246.any {
            it.contains("captchas") })
    }
}
