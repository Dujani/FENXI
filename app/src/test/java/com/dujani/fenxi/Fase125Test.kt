// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase125Test {
    private fun leer(ruta: String): String =
        listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }?.readText() ?: ""

    @Test fun mapaCalorTenueDifuminadoSinTaparVelas() {
        val grafico = leer(
            "src/main/java/com/dujani/fenxi/diseno/" +
                "GraficoIndicadores121.kt")
        // Fase 194: el tenue .02f + .13f no se veia en
        // la captura de Dujani; ahora alfa visible
        // .12f + .40f detras de las velas.
        assertTrue(grafico.contains("alpha = .07f"))
        assertTrue(grafico.contains(
            "MapaCalor194.alfaPico(intensidad)"))
        assertTrue(grafico.contains("altoFila * 5.0f"))
        // Ya no el pico intenso de la fase 122.
        assertTrue(!grafico.contains(".05f + .30f"))
        assertTrue(!grafico.contains("alpha = .16f"))
        // Velas distinguibles encima del difuminado.
        assertTrue(grafico.contains("se distingan"))
        assertTrue(grafico.contains("Color.Black.copy(alpha = .35f)"))
    }

    @Test fun version125() {
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
