// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.apis.ApisFaltantes246Core
import com.dujani.fenxi.apis.MotorReverse247Core
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase247Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version247() {
        assertEquals("1.14.17-fase253",
            VersionActual.NOMBRE)
        assertEquals(254, VersionActual.CODIGO)
    }

    @Test fun apartados247() {
        assertEquals(listOf("INICIO", "RADAR",
            "NOTICIAS", "BALLENAS", "MERCADO",
            "ALERTAS", "AUTO TRADING", "SIMULADOR",
            "ANACRONÍA", "IA", "SECCIONES", "AJUSTES"),
            MotorReverse247Core.apartados247)
    }

    @Test fun escaneoTodaLaApp247() {
        val fuentes = listOf(
            MotorReverse247Core.desdeCatalogo247(
                "kraken", "Kraken", "Precios",
                "https://api.kraken.com/0/public/Time",
                false, "https://docs.kraken.com/rest/",
                "BTC ETH"),
            MotorReverse247Core.desdeCatalogo247(
                "sosovalue", "SoSoValue", "Flujo ETF",
                "https://openapi.sosovalue.com/",
                true, "https://sosovalue.com/docs",
                "Flujo ETF"),
            MotorReverse247Core.desdeNoticias247(
                "Cointelegraph",
                "https://cointelegraph.com/rss",
                "Cripto", "RSS"),
            MotorReverse247Core.desdeNoticias247(
                "Anthropic oficial",
                "https://www.anthropic.com/news",
                "Oficial empresas", "HTML"),
            // Duplicada con catalogo: se deduplica.
            MotorReverse247Core.desdeBallenas247(
                ApisFaltantes246Core
                    .proveedor246("arkham")!!),
            MotorReverse247Core.desdeCatalogo247(
                "arkham", "Arkham", "Ballenas",
                "https://arkm.com", true,
                "https://arkm.com", "Entidades"))
        val r = MotorReverse247Core.escanear247(
            fuentes, emptySet())
        assertEquals(5, r.total)
        assertEquals(2, r.publicas)
        assertEquals(3, r.faltantes.size)
        // Noticias: RSS publica no falta; HTML si,
        // con accion Descubrir API autorizado.
        val noticias = r.faltantesDe("NOTICIAS")
        assertTrue(noticias.any {
            it.fuente.nombre == "Anthropic oficial" &&
            it.accion == ApisFaltantes246Core
                .AccionApi246
                .DESCUBRIR_API_SITIO_AUTORIZADO })
        assertFalse(noticias.any {
            it.fuente.nombre == "Cointelegraph" })
        // Mercado y ANACRONIA ven el faltante ETF.
        assertTrue(r.faltantesDe("MERCADO").any {
            it.fuente.id == "sosovalue" })
        assertTrue(r.faltantesDe("ANACRONÍA").any {
            it.fuente.id == "sosovalue" })
        // Con clave guardada deja de faltar.
        val conClave = MotorReverse247Core
            .escanear247(fuentes, setOf("sosovalue"))
        assertEquals(1, conClave.conClaveGuardada)
        assertFalse(conClave.faltantes.any {
            it.fuente.id == "sosovalue" })
        assertTrue(r.faltantes.all {
            it.fuente.motivoExacto.isNotBlank() })
    }

    @Test fun fuenteNuevaAutomatica247() {
        // Una fuente nueva en el registro entra sola
        // al escaneo sin tocar el motor.
        val nueva = MotorReverse247Core
            .desdeCatalogo247("nueva-fuente",
                "Fuente Nueva", "Personalizadas",
                "https://ejemplo.com/api", true,
                "https://ejemplo.com", "Datos")
        val r = MotorReverse247Core.escanear247(
            listOf(nueva), emptySet())
        assertEquals(1, r.faltantes.size)
        assertEquals("SECCIONES",
            r.faltantes[0].fuente.apartado)
    }

    @Test fun uiEnTodosLosApartados247() {
        val principales = fuente(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "PantallasPrincipales.kt")
        listOf("INICIO", "RADAR", "MERCADO",
            "ALERTAS", "NOTICIAS", "BALLENAS", "IA")
            .forEach { ap ->
                assertTrue(ap, principales.contains(
                    "MotorReverse247(nav, \"$ap\")") ||
                    principales.contains(
                        "MotorReverse247(nav, \"$ap\")"))
            }
        val secundarias = fuente(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "PantallasSecundarias.kt")
        listOf("AJUSTES", "SECCIONES").forEach { ap ->
            assertTrue(ap, secundarias.contains(
                "\"$ap\")"))
        }
        val trading = fuente(
            "src/main/java/com/dujani/fenxi/trading/" +
                "AutoTradingUi.kt")
        assertTrue(trading.contains("\"AUTO TRADING\")"))
        assertTrue(trading.contains("\"ANACRONÍA\")"))
        val simulador = fuente(
            "src/main/java/com/dujani/fenxi/analisis/" +
                "Simulador.kt")
        assertTrue(simulador.contains("\"SIMULADOR\")"))
        val secciones = fuente(
            "src/main/java/com/dujani/fenxi/pantallas/" +
                "SeccionesUi.kt")
        assertTrue(secciones.contains("\"SECCIONES\")"))
        val ui = fuente(
            "src/main/java/com/dujani/fenxi/apis/" +
                "MotorReverse247Ui.kt")
        listOf("personalizadas",
            "fuentesNoticias247",
            "proveedoresBallenas246",
            "BovedaProveedores.tiene",
            // Fase 248: panel oculto de la vista,
            // escaneo interno sigue vivo.
            "OCULTOS",
            "cada fuente nueva entra sola")
            .forEach { assertTrue(it, ui.contains(it)) }
        assertTrue(MotorReverse247Core.limites247.any {
            it.contains("captchas") })
    }
}
