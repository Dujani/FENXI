// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import com.dujani.fenxi.graficas.MiedoCodicia
import com.dujani.fenxi.graficas.MiedoCodiciaVivo236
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
        assertEquals("1.14.18-fase254",
            VersionActual.NOMBRE)
        assertEquals(255, VersionActual.CODIGO)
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

    @Test fun miedoCodiciaCalibradoBinance242() {
        // Hoy Binance 14, base alternative.me 19,
        // ajuste anterior +0: con mercado rojo,
        // noticias IA negativas, ballenas hacia
        // exchange y funding negativo el vivo
        // baja a la zona de 14, sin fijarlo a mano
        // y recalculando cada minuto.
        val variaciones = List(65) { -1.2 } +
            List(35) { 0.4 }
        val serie = (0..30).map { 100.0 - it * 0.05 }
        val vivo = MiedoCodiciaVivo236.vivo(
            MiedoCodicia(19, "Miedo extremo", 19,
                0L, 0L), variaciones, serie, 1000L,
            variaciones1h = List(60) { -0.3 } +
                List(40) { 0.1 },
            noticiasIa242 = -9.0,
            ballenas242 = -8.0,
            funding242 = -4.0,
            estables242 = -2.0,
            dominancia242 = -3.0)
        assertTrue("vivo " + vivo.valor,
            vivo.valor in 10..16)
        assertEquals(19, vivo.baseOficial236)
        assertTrue(vivo.ajusteVivo236 < 0)
        val main = fuente("src/main/java/com/dujani/fenxi/MainActivity.kt")
        assertTrue(main.contains("noticiasIa242"))
        assertTrue(main.contains("ballenas242"))
        assertTrue(main.contains("funding242"))
        assertTrue(main.contains("estables242"))
        assertTrue(main.contains("dominancia242"))
        assertTrue(main.contains("delay(60_000L)"))
    }

    @Test fun miedoExtraApartadoPorApartado242() {
        val extra = File("src/main/java/com/" +
            "dujani/fenxi/pantallas/" +
            "MiedoExtra242.kt").readText()
        listOf("LIBRO DE ÓRDENES",
            "INTERÉS ABIERTO", "OPCIONES",
            "CORRELACIÓN", "REDES Y BÚSQUEDA",
            "HISTÓRICO Y AVISO DE GIRO",
            "POR ACTIVO", "POR SECTOR",
            "MAPA DE CALOR", "ALERTAS DE GIRO",
            "BACKTEST", "EXPLICACIÓN DE COMPONENTES",
            "COMPARADOR BINANCE", "DIVERGENCIAS",
            "CALENDARIO DE IMPACTO",
            "SIMULADOR DE SENTIMIENTO",
            "WIDGET Y VOZ", "EXPORTAR INFORME",
            "PRÓXIMAMENTE").forEach {
            assertTrue(it, extra.contains(it)) }
        assertTrue(fuente("src/main/java/com/dujani/fenxi/pantallas/" +
            "PantallasPrincipales.kt")
            .contains("PanelMiedoExtra242(state)"))
    }

    @Test fun pandemiasNoticias242() {
        val rel = fuente("src/main/java/com/" +
            "dujani/fenxi/noticias/" +
            "RelevanciaNoticias.kt")
        assertTrue(rel.contains("Pandemias242"))
        assertTrue(rel.contains("pandemia"))
        assertTrue(rel.contains("covid"))
        assertTrue(rel.contains("brote"))
        val imp = fuente("src/main/java/com/" +
            "dujani/fenxi/noticias/" +
            "NoticiasImpacto.kt")
        assertTrue(rel.contains("PANDEMIA/BROTE"))
        assertTrue(imp.contains("emergencia sanitaria"))
    }
}
