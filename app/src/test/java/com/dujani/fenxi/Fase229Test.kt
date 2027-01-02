// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.nucleo.Motor224
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 229: Rust lo que faltaba, respaldo Kotlin. */
class Fase229Test {
    @Test fun version229() {
        assertEquals("1.14.18-fase254", VersionActual.NOMBRE)
        assertEquals(255, VersionActual.CODIGO)
    }

    @Test fun catalogos229() {
        val r = Motor224.respaldo(25,
            doubleArrayOf(4.0, 5.0, -3.0, 10.0, -1.0))
        assertEquals(2.0, r[0], 0.0)
        assertEquals(2.0, r[1], 0.0)
        assertEquals(listOf(2, 0, 1, 3),
            Motor224.radar100229(
                listOf(5.0, -3.0, 10.0, -1.0)))
    }

    @Test fun alertasNoticias229() {
        val a = Motor224.respaldo(26, doubleArrayOf(
            1000.0, 1.0, 110.0, 100.0, 1.0, 2000.0, 0.0, 60.0))
        assertEquals(listOf(1.0, 0.0, 1000.0), a.toList())
        val n = Motor224.respaldo(27, doubleArrayOf(
            3600.0, 2.0, 5.0, 0.0, 9.0, 3600.0))
        assertEquals(1.0, n[0], 0.0)
    }

    @Test fun portafolioGeometriaIconos229() {
        val p = Motor224.respaldo(28,
            doubleArrayOf(2.0, 75.0, 4.0, 25.0, -8.0))
        assertEquals(100.0, p[0], 0.0)
        assertEquals(75.0, p[1], 0.0)
        val g = Motor224.respaldo(29, doubleArrayOf(
            100.0, 50.0, 2.0, 10.0, 12.0, 9.0, 11.0,
            11.0, 13.0, 10.0, 12.0))
        assertEquals(9.0, g[0], 0.0)
        assertEquals(13.0, g[1], 0.0)
        assertTrue(Motor224.iconoValido229(160, 160, 5000))
    }
}
