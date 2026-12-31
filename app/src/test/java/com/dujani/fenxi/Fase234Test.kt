// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.analisis.Algoritmos31
import com.dujani.fenxi.analisis.AprendizajeAvanzado91
import com.dujani.fenxi.graficas.Vela
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.sin

/** Fase 234: ningun algoritmo implementable en
 *  PRÓXIMAMENTE · FALTAN VELAS habiendo velas reales
 *  (serie AVGO de 52 puntos de las capturas), Estado
 *  dentro del contorno de Consenso sin TOTAL y
 *  ANACRONÍA sin GANADORA ni etiquetas repetidas. */
class Fase234Test {

    @Test fun version234() {
        assertEquals("1.14.1-fase237", VersionActual.NOMBRE)
        assertEquals(238, VersionActual.CODIGO)
    }

    @Test fun algoritmosCalculanCon52Velas() {
        val serie = (0 until 52).map {
            100.0 + it * 0.4 + sin(it / 3.0) * 2.0 }
        val velas = serie.mapIndexed { i, c ->
            Vela(i * 3600000L, c - 0.3, c + 0.8,
                c - 0.8, c, 1000.0 + i * 10) }
        val r = Algoritmos31.calcular(serie, velas, 50)
        val porNombre = r.associateBy { it.nombre }
        listOf("Kelly", "GARCH", "HMM", "Clustering",
            "Fourier", "Backtesting", "Random Forest",
            "XGBoost", "LSTM", "Transformer",
            "Reinforcement (paper)", "Genético",
            "Red neuronal",
            "Regresión logística + KNN").forEach {
            assertNotNull(it, porNombre[it]?.puntuacion) }
        assertNotNull(
            AprendizajeAvanzado91.refuerzoProfundo(serie))
    }

    @Test fun estadoDentroContornoSinTotal() {
        val a = File("src/main/java/com/dujani/fenxi/" +
            "analisis/Algoritmos.kt").readText()
        assertFalse(a.contains("\" MS TOTAL\""))
        assertTrue(a.contains("sinEtiqueta234"))
        val panel = a.substring(
            a.indexOf("fun PanelEvidenciaConsenso174"))
        val estado = panel.indexOf(
            "EvidenciaVisual158(def")
        val consenso = panel.indexOf(
            "CONSENSO Y ALGORITMOS ")
        assertTrue(estado in 0 until consenso)
    }

    @Test fun anacroniaSinGanadoraNiRepetidas() {
        val mt = File("src/main/java/com/dujani/fenxi/" +
            "analisis/MaquinaTiempo.kt").readText()
        assertTrue(mt.contains(
            "fila159(\"TOCÓ EL OBJETIVO\""))
        assertFalse(mt.contains(
            "fila159(\"GANADORA"))
        assertFalse(mt.contains(
            "fila159(\"CON TODO:\""))
        assertTrue(mt.contains(
            "favorables.forEach"))
        assertTrue(mt.contains(
            "contrarias.forEach"))
        assertEquals(1, mt.split(
            "fila159(\"DECISIÓN:\"").size - 1)
    }
}
