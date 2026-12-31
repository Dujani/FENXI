// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.EventoMacro
import com.dujani.fenxi.analisis.ImpactoMacro
import com.dujani.fenxi.nucleo.NewsItem
import com.dujani.fenxi.nucleo.ProviderStatus
import com.dujani.fenxi.trading.CalendarioFundamental
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase196Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    private fun evento(instante: Long) = EventoMacro(
        id = "fed-fomc-prueba", organismo = "FED",
        titulo = "FOMC · Decisión de tasas",
        detalle = "prueba", instanteEn = instante,
        zonaOrigen = "America/New_York",
        impacto = ImpactoMacro.ALTO, enlace = "",
        fuente = "Reserva Federal")

    @Test fun regimenOcultoSinQuitarLogicaTecho() {
        val principales = leer(
            "pantallas/PantallasPrincipales.kt")
        assertFalse(principales.contains(
            "Regimen187(state)"))
        val complementos = leer(
            "trading/ComplementosTrading.kt")
        // La logica del techo sigue dentro para
        // Oportunidad y disciplina.
        assertTrue(complementos.contains(
            "regimen183(state.quotes)"))
        assertTrue(complementos.contains(
            "techoExposicionPct"))
    }

    @Test fun calendarioConFechaHoraReales() {
        val ahora = 1_800_000_000_000L
        val texto = CalendarioFundamental.textoCalendario196(
            listOf(evento(ahora + 86_400_000L)),
            ahora, false, emptyList())
        assertTrue(texto.contains("FED"))
        assertTrue(texto.contains("FOMC"))
        assertTrue(texto.contains(
            CalendarioFundamental.fechaHora196(
                ahora + 86_400_000L)))
        assertFalse(texto.contains(
            "SIN DATO cargado todavia"))
    }

    @Test fun calendarioMotivoExactoSinInventar() {
        val estados = listOf(
            ProviderStatus("Reserva Federal", false, 0,
                "Error: timeout", 0L, "sin datos"),
            ProviderStatus("BEA", false, 0,
                "Sin eventos legibles", 0L,
                "sin datos"))
        val texto = CalendarioFundamental.textoCalendario196(
            emptyList(), 0L, false, estados)
        assertTrue(texto.contains("Motivo exacto"))
        assertTrue(texto.contains("timeout"))
        assertFalse(texto.contains(
            "SIN DATO cargado todavia"))
        val cargando = CalendarioFundamental.textoCalendario196(
            emptyList(), 0L, true, emptyList())
        assertTrue(cargando.contains("CARGANDO"))
        assertTrue(cargando.contains("sin clave"))
    }

    @Test fun fundamentalSinDuplicadoGanancias() {
        val noticias = listOf(
            NewsItem("BTC sube fuerte", "", "prueba",
                "es", "cripto", 0L, ""),
            NewsItem("Mercado cae hoy", "", "prueba",
                "es", "cripto", 0L, ""))
        val texto = CalendarioFundamental.textoFundamental196(
            emptyList(), noticias, 0L, false,
            emptyList())
        assertTrue(texto.contains(
            "1 alcistas y 1 bajistas de 2 noticias"))
        assertFalse(texto.contains("PROXIMAMENTE"))
        assertFalse(texto.contains("Ganancias"))
        val complementos = leer(
            "trading/ComplementosTrading.kt")
        assertTrue(complementos.contains(
            "textoFundamental196"))
        assertFalse(complementos.contains(
            "fundamental183(state.eventosMacro"))
    }

    @Test fun calendarioSeCargaAlAbrirNoticias() {
        val main = leer("MainActivity.kt")
        assertTrue(main.contains(
            "pantalla43 == \"010\""))
        assertTrue(main.contains("cargarCalendario()"))
    }

    @Test fun version196() {
        val gradle = File("build.gradle.kts")
            .readText()
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.CODIGO_GRADLE))
    }
}
