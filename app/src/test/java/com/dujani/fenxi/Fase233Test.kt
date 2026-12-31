// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Anacronia203
import com.dujani.fenxi.analisis.Anacronia225
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 233: ANACRONÍA y Detalle tal cual capturas
 *  de Dujani (ZEC 4H), DECISIÓN intacta y sin tocar
 *  la lógica del simulador. */
class Fase233Test {

    private fun resultado(
        direccion: Anacronia203.Direccion203,
        consenso: Double) = Anacronia203.Resultado203(
        direccion, consenso, false, 2, 6,
        "MOTIVO", emptyList(), emptyList())

    @Test fun version233() {
        assertEquals("1.13.7-fase233", VersionActual.NOMBRE)
        assertEquals(234, VersionActual.CODIGO)
    }

    @Test fun conTodoDireccionConfirmacionSimples() {
        val u = Anacronia225.decidir225(
            resultado(Anacronia203.Direccion203.NO_ENTRAR,
                -7.0),
            "LONG", confirmado = true,
            entradaFormateada = "$977.47 USD",
            faltaPct = 0.0, confianzaSimulador = 70,
            riesgoBeneficio = 2.0)
        // DECISIÓN intacta: NO ENTRAR manda.
        assertTrue(u.principal.startsWith("NO ENTRAR"))
        assertEquals("VENDER/CORTO", u.conTodo)
        assertEquals("VENDER/CORTO", u.direccion)
        assertEquals("$977.47 USD", u.confirmacion)
    }

    @Test fun largoSimple() {
        val u = Anacronia225.decidir225(
            resultado(Anacronia203.Direccion203.LARGO,
                42.0),
            "LONG", confirmado = true,
            entradaFormateada = "$977.47 USD",
            faltaPct = 0.0, confianzaSimulador = 70,
            riesgoBeneficio = 2.0)
        assertEquals("COMPRAR/LARGO", u.conTodo)
        assertEquals("COMPRAR/LARGO", u.direccion)
        assertEquals("$977.47 USD", u.confirmacion)
    }

    @Test fun panelTalCualCapturas() {
        val mt = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo.kt").readText()
        assertTrue(mt.contains(
            "fila159(\"OBJETIVO:\""))
        assertTrue(mt.contains("0xFF3FA9F5"))
        assertTrue(mt.contains(
            "\"SIMULADOR \" +"))
        assertTrue(mt.contains(
            "\"STOP LOSS O EL DATO CADUCA\""))
        assertTrue(mt.contains(
            "\"GANADORA TOCÓ EL OBJETIVO\""))
        assertTrue(mt.contains("\"NEUTRO\""))
        assertTrue(mt.contains("\"NO TOCÓ OBJETIVO\""))
        assertFalse(mt.contains(
            "fila159(\"HISTORIAL:\""))
        assertFalse(mt.contains(
            "fila159(\"TRADING\""))
        assertFalse(mt.contains(
            "\"GANADORA (HISTORIAL)\""))
        assertFalse(mt.contains(
            "\"PERDEDORA (HISTORIAL)\""))
        val pant = File("src/main/java/com/dujani/" +
            "fenxi/pantallas/PantallasPrincipales.kt")
            .readText()
        assertTrue(pant.contains("TextAlign.Center"))
        assertTrue(pant.contains("MAX 24 H: "))
    }
}
