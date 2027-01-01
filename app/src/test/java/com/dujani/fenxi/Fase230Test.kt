// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.nucleo.Motor224
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fase 230: Rust puntos 1 al 5, respaldo Kotlin. */
class Fase230Test {
    @Test fun version230() {
        assertEquals("1.14.11-fase247", VersionActual.NOMBRE)
        assertEquals(248, VersionActual.CODIGO)
    }

    @Test fun catalogoNoticias230() {
        val r = Motor224.respaldoTexto230(31, arrayOf(
            "BTCUSDT", "BTC/USDT", "ETHUSD",
            "ex226-binance-btc"))
        assertEquals(listOf(0.0, 0.0, 2.0, 3.0), r.toList())
        assertEquals(listOf(0, 0, 2),
            Motor224.deduplicarCatalogo230(
                listOf("BTCUSDT", "BTCUSD", "ETHUSDT")))
        val n = Motor224.respaldoTexto230(32, arrayOf(
            "Bitcoin sube tras compra de Binance",
            "Bitcoin sube tras compra Binance hoy",
            "Apple presenta resultados trimestrales"))
        assertEquals(0.0, n[0], 0.0)
        assertEquals(0.0, n[3], 0.0)
        assertEquals(2.0, n[6], 0.0)
        assertTrue(n[1] >= 2.0)
    }

    @Test fun geometriaCacheLectura230() {
        val datos = ArrayList<Double>()
        datos += listOf(100.0, 50.0, 20.0)
        for (i in 0 until 20) {
            val p = 100.0 + i
            datos += listOf(p, p + 2, p - 2, p + 1)
        }
        val g = Motor224.respaldo(33,
            datos.toDoubleArray())
        assertEquals(29, g.size)
        assertEquals(98.0, g[0], 0.0)
        assertEquals(121.0, g[1], 0.0)
        val c = Motor224.respaldo(34, doubleArrayOf(
            300000.0, 1000.0, 3.0,
            400000.0, 900.0, 1.0,
            100000.0, 100.0, 1.0,
            50.0, 950.0, 0.0))
        assertEquals(1.0, c[0], 0.0)
        assertEquals(2.0, c[2], 0.0)
        val l = Motor224.respaldo(35, doubleArrayOf(
            1.0, 4.0, 10.0, -1.0, 20.0, 30.0))
        assertEquals(3.0, l[0], 0.0)
        assertEquals(1.0, l[1], 0.0)
        assertEquals(20.0, l[4], 0.0)
    }
}
