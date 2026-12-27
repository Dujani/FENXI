// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase174Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun analisisIaPropioYFuenteUniforme() {
        val alg = leer("analisis/Algoritmos31.kt")
        val inicio = alg.indexOf("fun AnalisisIa10_95")
        val fin = alg.indexOf(
            "fun PanelEvidenciaConsenso174")
        val cuerpo = alg.substring(inicio, fin)
        // Solo sesgo/noticia/SEC, sin evidencia ni
        // consenso dentro de Analisis IA.
        assertTrue(cuerpo.contains("RESUMEN NOTICIA"))
        assertTrue(cuerpo.contains("ResumenSecBreve158"))
        assertFalse(cuerpo.contains("EvidenciaVisual158"))
        assertFalse(cuerpo.contains("PanelAlgoritmos31"))
        assertTrue(alg.contains(
            "PanelEvidenciaConsenso174"))
        val pant = leer("pantallas/PantallasPrincipales.kt")
        assertFalse(pant.contains(
            "resumenSenal43(it) } ?: \"Sin cotización " +
                "para analizar este activo.\",\n" +
                "                color = Crema42, " +
                "fontSize = 15.sp)"))
    }

    @Test fun resumenExtensoArribaYBotonPublico() {
        val alg = leer("analisis/Algoritmos31.kt")
        assertTrue(alg.contains("fun ResumenIaExtenso174"))
        assertTrue(alg.contains("RESUMEN IA EXTENSO"))
        assertTrue(alg.contains("quienPublico(noticia)"))
        assertTrue(alg.contains("estado?.etiqueta"))
        val pant = leer("pantallas/PantallasPrincipales.kt")
        val iExtenso = pant.indexOf(
            "ResumenIaExtenso174(state, def)")
        val iAnalisis = pant.indexOf(
            "AnalisisIa10_95(state, def)", iExtenso)
        val iConsenso = pant.indexOf(
            "PanelEvidenciaConsenso174(state, def)",
            iAnalisis)
        assertTrue(iExtenso >= 0 && iAnalisis > iExtenso)
        assertTrue(iConsenso > iAnalisis)
    }

    @Test fun version174() {
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.NOMBRE))
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
    }
}
