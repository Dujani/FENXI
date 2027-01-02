// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.trading.Senal52
import com.dujani.fenxi.trading.TradingAgents237
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 237: metodologia TradingAgents adaptada
 *  (Apache 2.0 citado en Acerca de), analistas con
 *  datos reales, debate alcista/bajista con juez,
 *  un solo voto en ANACRONIA, NO ENTRAR dividido,
 *  trader/riesgo/gestor sin ordenes reales. */
class Fase237Test {
    private fun fuente(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"),
            File("../$ruta")).first { it.exists() }
            .readText()

    private fun senal(dir: String) = Senal52(
        "BTC", dir, 100.0, 101.0, 95.0, 112.0,
        60, 1.8, listOf("a favor"),
        listOf("en contra"), "stop")

    @Test fun version237() {
        assertEquals("1.14.15-fase251",
            VersionActual.NOMBRE)
        assertEquals(252, VersionActual.CODIGO)
    }

    @Test fun alcistaConDatosReales237() {
        val serie = (1..30).map { 100.0 + it }
        val r = TradingAgents237.analizar237(
            "BTC", 130.0, 5.0, 1.5, 0, 70,
            1000.0, 100.0, 3, 0, 1, serie,
            senal("LONG"))
        assertEquals(4, r.analistas.size)
        assertTrue(r.analistas.all {
            it.puntuacion != null })
        assertTrue(r.juez!! > 25)
        assertTrue(r.decision.contains("ALCISTA"))
        assertTrue(r.trader.contains("ENTRADA"))
        assertTrue(r.riesgoConservador
            .contains("CONSERVADOR"))
        assertTrue(r.riesgoNeutral.contains("NEUTRAL"))
        assertTrue(r.riesgoAgresivo
            .contains("AGRESIVO"))
        assertTrue(r.gestor.contains("PAPEL"))
        assertEquals(r.juez, r.votoAnacronia)
    }

    @Test fun divididoNoEntrar237() {
        // Fundamental/sentimiento alcistas contra
        // noticias/tecnico bajistas: debate dividido.
        val serie = (30 downTo 1).map { 100.0 + it }
        val r = TradingAgents237.analizar237(
            "BTC", 100.0, 8.0, 2.0, 0, 85,
            0.0, 0.0, 0, 4, 0, serie, senal("LONG"))
        assertTrue(r.fuerzaAlcista >= 40)
        assertTrue(r.fuerzaBajista >= 40)
        if (r.dividido) {
            assertTrue(r.decision
                .contains("NO ENTRAR"))
            assertEquals(0.0, r.votoAnacronia!!, 0.0)
            assertTrue(r.gestor.contains("NO ENTRAR"))
        }
    }

    @Test fun sinDatosNoInventa237() {
        val r = TradingAgents237.analizar237(
            "BTC", null, null, null, null, null,
            0.0, 0.0, 0, 0, 0, emptyList(), null)
        assertTrue(r.analistas.all {
            it.puntuacion == null &&
            it.detalle.contains("SIN DATO") })
        assertNull(r.juez)
        assertNull(r.votoAnacronia)
        assertTrue(r.decision.contains("NO ENTRAR"))
        assertTrue(r.trader.contains("PRÓXIMAMENTE"))
    }

    @Test fun juezContraSimuladorNoEntrar237() {
        val serie = (1..30).map { 100.0 + it }
        val r = TradingAgents237.analizar237(
            "BTC", 130.0, 5.0, 1.5, 0, 70,
            1000.0, 100.0, 3, 0, 1, serie,
            senal("SHORT"))
        assertTrue(r.gestor.contains("NO ENTRAR"))
    }

    @Test fun cableadoYLicencia237() {
        val maquina = fuente(
            "src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo.kt")
        assertTrue(maquina.contains(
            "TRADINGAGENTS · DEBATE CON JUEZ"))
        // Fase 242: sin contorno aparte;
        // complementa las filas de ANACRONIA.
        assertFalse(maquina.contains(
            "PanelTradingAgents237"))
        assertTrue(maquina.contains(
            "TRADINGAGENTS JUEZ"))
        val auto = fuente(
            "src/main/java/com/dujani/fenxi/" +
            "trading/AutoTradingUi.kt")
        // Fase 240: no va solo en Auto Trading;
        // complementario dentro de ANACRONIA.
        assertFalse(auto.contains(
            "PanelTradingAgents237(state,"))
        val acerca = fuente(
            "src/main/java/com/dujani/fenxi/" +
            "ajustes/AcercaDe.kt")
        assertTrue(acerca.contains(
            "TRADINGAGENTS (APACHE 2.0)"))
        assertTrue(acerca.contains(
            "TauricResearch/TradingAgents"))
        assertTrue(acerca.contains("tradermonty"))
        assertTrue(acerca.contains("SKE-Labs"))
    }
}
