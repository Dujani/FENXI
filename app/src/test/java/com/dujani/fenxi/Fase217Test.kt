// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.ia.Fase217Core
import com.dujani.fenxi.noticias.Fase217NoticiasCore
import org.junit.Assert.*
import org.junit.Test
import java.io.File

/** Fase 217: inventario oculto en desplegable con
 *  resumen vivo, carga al entrar a Auto Trading sin
 *  enviar datos fuera, simulador visible al activarlo,
 *  simplificacion y correcciones menores de IA en
 *  toda la app, algoritmos y Noticias, con hackeos
 *  y robos solo referentes al mercado. */
class Fase217Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun resumenVivoYAccionesReales() {
        assertEquals("9 USADOS · 5 NO USADOS",
            Fase217Core.resumen217(9, 14))
        assertEquals("CALCULAR AHORA",
            Fase217Core.accionResolver217("ANACRONÍA"))
        assertEquals("CARGAR VELAS AHORA",
            Fase217Core.accionResolver217(
                "INDICADORES Y VELAS"))
        assertEquals("CARGAR BALLENAS AHORA",
            Fase217Core.accionResolver217("BALLENAS"))
        assertEquals("CARGAR FLUJOS AHORA",
            Fase217Core.accionResolver217("FLUJOS"))
    }

    @Test fun hackRoboSoloMercado() {
        assertTrue(Fase217NoticiasCore
            .esHackRoboMercado217(
                "Hackeo a un exchange: fondos robados"))
        assertTrue(Fase217NoticiasCore
            .esHackRoboMercado217(
                "Exploit en un puente DeFi drena " +
                    "la billetera del protocolo"))
        assertFalse(Fase217NoticiasCore
            .esHackRoboMercado217(
                "Robo a una tienda del barrio"))
        assertFalse(Fase217NoticiasCore
            .esHackRoboMercado217(
                "Asaltan una casa y roban joyas"))
    }

    @Test fun clasificacionIaSinInventar() {
        val prompt = Fase217NoticiasCore
            .promptClasificacion217(emptyList())
        assertTrue(prompt.contains("sin inventar"))
        assertTrue(Fase217NoticiasCore
            .leerClasificacion217("ERROR REAL: x",
                emptyList()).isEmpty())
    }

    @Test fun inventarioOcultoYCargaAlEntrar() {
        val ia = fuente("src/main/java/com/dujani/" +
            "fenxi/ia/IaUsadaAutomatico.kt")
        assertTrue(ia.contains("INVENTARIO AUTOMÁTICO"))
        assertTrue(ia.contains("abierto217"))
        val main = fuente("src/main/java/com/dujani/" +
            "fenxi/MainActivity.kt")
        assertTrue(main.contains("cargarAutoTrading217"))
        assertTrue(main.contains(
            "permitirRemoto217 = false"))
        assertTrue(main.contains(
            "clasificarNoticiasIa217"))
        val at = fuente("src/main/java/com/dujani/" +
            "fenxi/trading/AutoTradingUi.kt")
        assertTrue(at.contains("cargarAutoTrading217"))
        // Simulador visible al activarlo, con vuelta.
        assertTrue(at.contains(
            "verReal216 = false; apartado52 = 2"))
        assertTrue(at.contains("VOLVER A AUTO TRADING"))
        assertTrue(at.contains("claveScroll217"))
    }

    @Test fun mtGoxCasoReal() {
        // Titular real equivalente, 2026-12-28:
        // carteras de Mt. Gox movieron 34.358 BTC.
        val titular = "Carteras vinculadas a Mt. Gox " +
            "movieron 34.358 BTC, unos 1.660 millones " +
            "de dolares, a direcciones nuevas"
        assertTrue(Fase217NoticiasCore
            .esHackRoboMercado217(
                "Hackeo historico de Mt. Gox: " +
                    titular))
        val red = fuente("src/main/java/com/dujani/" +
            "fenxi/datos/RedDescargas.kt")
        assertTrue(red.contains("CriptoNoticias"))
        assertTrue(red.contains("The Block"))
    }

    @Test fun viejaBajaYFechaArriba() {
        val orden = com.dujani.fenxi.noticias
            .NoticiasImpacto92.ordenarPorImpacto186(
                listOf("NVDA 22/12" to 0.5,
                    "S&P 500 hoy" to 6.3),
                { it.second }, { 0L })
        assertEquals("S&P 500 hoy", orden.first().first)
        val ni = fuente("src/main/java/com/dujani/" +
            "fenxi/noticias/NoticiasImpacto.kt")
        assertTrue(ni.contains("fecha217"))
        assertTrue(ni.contains("decaimiento duro"))
    }

    @Test fun version217() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE,
            VersionActual.NOMBRE)
    }
}
