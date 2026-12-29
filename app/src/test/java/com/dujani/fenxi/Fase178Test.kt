// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.GraficosVelas
import com.dujani.fenxi.pantallas.MiedoGrafico90
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase178Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta")
            .readText()

    @Test fun botonesAlternativeYPropioOcultos() {
        val ui = leer("pantallas/PantallasPrincipales.kt")
        assertFalse(ui.contains("Chip43(\"ALTERNATIVE.ME\""))
        assertFalse(ui.contains(
            "Chip43(\"CÁLCULO PROPIO FĒNXĪ\""))
        // Dato y calculo siguen por dentro, deslizando.
        assertTrue(ui.contains("miedoPropio120 = true"))
        assertTrue(ui.contains("miedoPropio120 = false"))
        assertTrue(ui.contains("resultadoPropio120"))
    }

    @Test fun temporalidadesUnaSolaFilaDerechaIzquierda() {
        assertEquals(listOf("15S", "30S", "1M", "5M",
            "15M", "30M", "1H", "4H", "12H", "1D", "1S",
            "1MES"), GraficosVelas.temporalidades)
        // Fase 219: orden invertido pedido por Dujani,
        // 15S izquierda hasta 1MES derecha, aparte de
        // la temporalidad de las graficas.
        assertEquals("15S",
            GraficosVelas.temporalidades.first())
        assertEquals("1MES",
            GraficosVelas.temporalidades.last())
        val ui = leer("pantallas/PantallasPrincipales.kt")
        assertFalse(ui.contains(
            "GraficosVelas.temporalidades.reversed()"))
        assertFalse(ui.contains(
            "GraficosVelas.temporalidades.chunked(6)"))
        assertTrue(ui.contains("temporalidad_miedo219"))
    }

    @Test fun mesesQuedanYVersion178() {
        assertEquals(12, MiedoGrafico90.temporalidades.size)
        assertEquals("12MESES",
            MiedoGrafico90.temporalidades.last())
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
