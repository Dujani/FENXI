// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.pantallas.CalculoPropio145
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Fase145Test {
    private fun leer(ruta: String) = File(ruta).readText()

    @Test fun intervaloEsLaTemporalidadDeLaGrafica145() {
        assertEquals(15_000L,
            CalculoPropio145.intervaloMs("15S"))
        assertEquals(5 * 60_000L,
            CalculoPropio145.intervaloMs("5M"))
        assertEquals(3_600_000L,
            CalculoPropio145.intervaloMs("1H"))
        assertEquals(4 * 3_600_000L,
            CalculoPropio145.intervaloMs("4H"))
        assertEquals(86_400_000L,
            CalculoPropio145.intervaloMs("1D"))
        // Cubeta: mismo analisis dentro de la
        // temporalidad, nuevo al entrar en la siguiente.
        val base = 5 * 60_000L * 1000
        assertEquals(
            CalculoPropio145.claveCubeta(base, "5M"),
            CalculoPropio145.claveCubeta(base + 60_000, "5M"))
        assertFalse(
            CalculoPropio145.claveCubeta(base, "5M") ==
                CalculoPropio145.claveCubeta(
                    base + 5 * 60_000, "5M"))
        assertEquals("CADA 5M",
            CalculoPropio145.etiqueta("5M"))
        assertTrue(CalculoPropio145.esperaMs(base, "1MES")
            in 1_000L..60_000L)
    }

    @Test fun calculoPropioUsaTemporalidadGrafica145() {
        val ui = leer("src/main/java/com/dujani/fenxi/" +
            "pantallas/PantallasPrincipales.kt")
        // Fase 219: temporalidad de miedo/codicia
        // aparte de las graficas, orden 15S..1MES.
        assertTrue(ui.contains("temporalidad_miedo219"))
        assertTrue(ui.contains("CalculoPropio145.claveCubeta"))
        assertFalse(ui.contains(
            "GraficosVelas.temporalidades.reversed()"))
        assertFalse(ui.contains(".elegir(contexto120, t)"))
        assertFalse(ui.contains("\"CADA HORA\""))
        assertFalse(ui.contains("hora120"))
        val gradle = leer("build.gradle.kts")
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
