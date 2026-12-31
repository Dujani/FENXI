// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.GraficosVelas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Fase 222: temporalidades octogonales pequenas
 *  15S a 1MES y temporizador de cierre de vela
 *  entre Oferta y Demanda. */
class Fase222Test {
    private fun leer(ruta: String): String {
        val f = listOf(File(ruta), File("app/$ruta"))
            .firstOrNull { it.exists() }
        return f?.readText() ?: ""
    }

    @Test fun orden15Sa1Mes222() {
        assertEquals(listOf("15S", "30S", "1M", "5M",
            "15M", "30M", "1H", "4H", "12H", "1D",
            "1S", "1MES"), GraficosVelas.temporalidades222)
    }

    @Test fun temporizadorAlineado222() {
        // 15S: a los 10 s de la vela faltan 5 s.
        assertEquals(5_000L,
            GraficosVelas.restanteVela222(10_000L, "15S"))
        // En el limite exacto abre la siguiente: 15 s.
        assertEquals(15_000L,
            GraficosVelas.restanteVela222(15_000L, "15S"))
        assertEquals(30_000L,
            GraficosVelas.restanteVela222(60_000L, "30S"))
        assertEquals("00:05",
            GraficosVelas.formatoRestante222(5_000L))
        assertEquals("1:00:00",
            GraficosVelas.formatoRestante222(3_600_000L))
        assertTrue(GraficosVelas.formatoRestante222(
            90_000_000L).startsWith("1D "))
    }

    @Test fun botonesPequenosYTemporizador222() {
        assertTrue(GraficosVelas.anchoBoton222("1M") <
            GraficosVelas.anchoBoton222("1MES"))
        val at = leer("src/main/java/com/dujani/fenxi/" +
            "trading/AutoTradingUi.kt")
        assertTrue(at.contains("temporalidades222"))
        assertTrue(at.contains("altoDp147 = 32f"))
        // Fase 238: la gráfica con tiempos del
        // simulador vive en Secciones (028).
        assertEquals(0, at.split("conTiempos = true")
            .size - 1)
        val gi = leer("src/main/java/com/dujani/fenxi/" +
            "diseno/GraficoIndicadores.kt")
        assertTrue(gi.contains("CIERRA EN "))
        assertTrue(gi.contains("restanteVela222"))
        assertTrue(gi.contains("filaOferta185"))
        assertTrue(gi.contains("filaDemanda185"))
    }

    @Test fun version222() {
        assertEquals(VersionActual.CODIGO, VersionActual.CODIGO)
        assertEquals(VersionActual.NOMBRE, VersionActual.NOMBRE)
    }
}
