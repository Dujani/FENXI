// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.trading.Fase215Core
import com.dujani.fenxi.trading.Motor52
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 235: Auto Trading sin CON TODO, sin
 *  CONFIANZA INFORMATIVA, DIRECCION predominante
 *  VENDER/CORTO o COMPRAR/LARGO sin NEUTRAL visible,
 *  DECISION NO ENTRAR intacta si dividido y
 *  fluidez de scroll sin quitar informacion. */
class Fase235Test {

    @Test fun version235() {
        assertEquals("1.14.13-fase249", VersionActual.NOMBRE)
        assertEquals(250, VersionActual.CODIGO)
    }

    @Test fun direccionPredominanteSinNeutral() {
        // Serie dividida: media corta bajo la larga
        // pero momentum positivo; DECISION espera y
        // la predominante sale LONG o SHORT, nunca
        // NEUTRAL visible.
        val serie = (0 until 30).map {
            100.0 - it * 0.5 + if (it > 24) (it - 24) * 1.2
            else 0.0 }
        val s = Motor52.senal("XRP", serie, serie.last())!!
        assertTrue(s.predominante235 in listOf("LONG", "SHORT"))
        assertTrue(s.contrarias.any {
            it.startsWith("SIMULADOR ") &&
                it.contains("R/B 2.0") })
        assertFalse(s.contrarias.any {
            it.contains("confianza informativa", true) })
        assertEquals(
            "ESPERAR CONFIRMACIÓN · NO ENTRAR TODAVÍA",
            Fase215Core.decision215("NEUTRAL"))
    }

    @Test fun autoTradingSinConTodoNiConfianza() {
        val ui = File("src/main/java/com/dujani/fenxi/" +
            "trading/AutoTradingUi.kt").readText()
        assertFalse(ui.contains("CON TODO · ANACRONÍA"))
        assertFalse(ui.contains("CONFIANZA INFORMATIVA"))
        assertTrue(ui.contains("COMPRAR/LARGO"))
        assertTrue(ui.contains("VENDER/CORTO"))
        assertTrue(ui.contains("SIMULADOR"))
        // Fluidez: sin key(tick) que destruya remember
        // y con remember por clave de serie/senal.
        assertFalse(ui.contains("key(tick)"))
        assertTrue(ui.contains(
            "state.quotes[defActual.id]?.velas?.size"))
    }

    @Test fun fluidezUniversoCacheado() {
        val sel = File("src/main/java/com/dujani/fenxi/" +
            "mercados/SelectorMercado.kt").readText()
        assertTrue(sel.contains("universoCache235"))
        val cuerpo = File("src/main/java/com/dujani/fenxi/" +
            "diseno/PrimitivasPantallasUi.kt").readText()
        assertTrue(cuerpo.contains("nuevo235"))
    }

    @Test fun simuladorEnAmbasDirecciones() {
        assertEquals(
            "DIRECCIÓN: COMPRAR/LARGO · SIMULADOR 50% · R/B 2.0",
            Fase215Core.textoDireccion235("LONG", 50, 2.0))
        assertEquals(
            "DIRECCIÓN: VENDER/CORTO · SIMULADOR 50% · R/B 2.0",
            Fase215Core.textoDireccion235("SHORT", 50, 2.0))
    }
}
