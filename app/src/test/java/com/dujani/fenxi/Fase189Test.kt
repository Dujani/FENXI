// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase189Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun sinEvidenciaBajoFilaDatos() {
        val ui = leer("diseno/PrimitivasPantallasUi.kt")
        assertFalse(ui.contains("EVIDENCIA FONDOS/ETF Y"))
        assertFalse(ui.contains("evidenciaAbierta151"))
        assertFalse(ui.contains("textoCompleto151()"))
        assertTrue(ui.contains("filaBajoPuntos184"))
        assertTrue(ui.contains("Fase 189"))
    }

    @Test fun anacroniaSesionesFechaOrdenConfirmacion() {
        val mt = leer("analisis/MaquinaTiempo.kt")
        assertTrue(mt.contains("Text(valor, color = Cobre41"))
        assertTrue(mt.contains("textAlign = TextAlign.End"))
        assertTrue(mt.contains("hh:mm a"))
        assertFalse(mt.contains("fecha159 + \" TU HORA\""))
        assertTrue(mt.indexOf("\"NO ENTRAR\"") <
            mt.indexOf("\"CONFIRMACIÓN DE ENTRADA:\""))
        assertTrue(File("src/main/java/com/dujani/fenxi/" +
            "analisis/AnacroniaDecisionUnica.kt").readText()
            .contains("textoConfirmacion204"))
        assertFalse(mt.contains("CUANDO LA VELA LLEGUE"))
        assertFalse(mt.contains("VELA COMPLETA EN"))
        assertFalse(mt.contains("PARA COMPRAR/LARGO ALCISTA"))
        assertFalse(mt.contains("PARA VENDER/CORTO BAJISTA"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(
            VersionActual.NOMBRE_GRADLE))
    }
}
