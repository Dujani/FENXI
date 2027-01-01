// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 242: TradingAgents complementa las
 *  funciones de ANACRONIA sin boton aparte y
 *  Simulador con grafica debajo del activo. */
class Fase242Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    @Test fun version242() {
        assertEquals("1.14.6-fase242",
            VersionActual.NOMBRE)
        assertEquals(243, VersionActual.CODIGO)
    }

    @Test fun tradingAgentsComplementa242() {
        val maquina = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "analisis/MaquinaTiempo.kt")
        assertFalse(maquina.contains(
            "PanelTradingAgents237"))
        listOf("TRADINGAGENTS JUEZ",
            "riesgoNeutral", "ta242.gestor",
            "INVESTIGADOR ALCISTA",
            "INVESTIGADOR BAJISTA", "ta242.trader",
            "ANALISTA TECNICO",
            "ANALISTA FUNDAMENTAL",
            "ANALISTA DE SENTIMIENTO",
            "ANALISTA DE NOTICIAS",
            "riesgoAgresivo", "riesgoConservador",
            "UN SOLO VOTO").forEach {
            assertTrue(it, maquina.contains(it)) }
    }

    @Test fun simulador242() {
        val sim = fuente(
            "src/main/java/com/dujani/fenxi/" +
                "analisis/Simulador.kt")
        assertFalse(sim.contains(
            "Etiqueta43(\"TEMPORALIDAD"))
        assertTrue(sim.contains(
            "filaBajoPuntos184"))
        assertTrue(sim.contains(
            "FilaDatos184Ui(state, def)"))
        // Grafica debajo del selector del activo
        // y antes de CAPITAL.
        assertTrue(sim.indexOf("SelectorMercado71") <
            sim.indexOf("Grafico43("))
        assertTrue(sim.indexOf("Grafico43(") <
            sim.indexOf("DatoSim69(\"CAPITAL\""))
        assertTrue(sim.contains(
            "alturaMinimaBase177 = 34f"))
    }
}
