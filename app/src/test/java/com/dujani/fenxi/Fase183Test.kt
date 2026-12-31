// © 2026 Dujani. Todos los derechos reservados.
package com.dujani.fenxi

import com.dujani.fenxi.graficas.Vela
import com.dujani.fenxi.nucleo.Quote
import com.dujani.fenxi.trading.EstadoTrading52
import com.dujani.fenxi.trading.Habilidades183
import org.junit.Assert.*
import org.junit.Test
import java.io.File

class Fase183Test {
    private fun leer(ruta: String) =
        File("src/main/java/com/dujani/fenxi/$ruta").readText()

    private fun quote(id: String, var24: Double,
                      serie: List<Double>,
                      var1h: Double? = null) = Quote(
        assetId = id, precio = serie.lastOrNull() ?: 100.0,
        variacion24h = var24, serie = serie,
        fuente = "prueba", actualizadoEn = 0L,
        variacion1h = var1h)

    @Test fun regimenAmplitudYTecho() {
        val serie = (1..30).map { 100.0 + it }
        val quotes = mapOf(
            "btc" to quote("btc", 2.0, serie),
            "eth" to quote("eth", 1.0, serie),
            "xrp" to quote("xrp", -1.0, serie.reversed()))
        val r = Habilidades183.regimen183(quotes)
        assertEquals(66.66, r.amplitudPct!!, 0.1)
        assertTrue(r.techoExposicionPct >= 50)
        assertEquals(0, Habilidades183.regimen183(
            emptyMap()).techoExposicionPct)
    }

    @Test fun swingBloqueadoPorRegimen() {
        val serie = (1..30).map { 100.0 + it }
        val bloqueado = Habilidades183.swing183(
            mapOf("btc" to quote("btc", 2.0, serie)), 20)
        assertTrue(bloqueado.first().contains("Bloqueado"))
        val libre = Habilidades183.swing183(
            mapOf("btc" to quote("btc", 2.0, serie)), 65)
        assertTrue(libre.first().contains("BTC"))
    }

    @Test fun disciplinaYTamano() {
        val e = EstadoTrading52()
        val filas = Habilidades183.disciplina183(e, 65)
        assertTrue(filas.any { it.startsWith("PASA") })
        assertTrue(filas.last().contains("Tamano por riesgo"))
        assertTrue(filas.last().contains(
            "Sin ejecutar ordenes reales"))
        e.killSwitch = true
        assertTrue(Habilidades183.disciplina183(e, 65)
            .any { it.startsWith("NO PASA") })
    }

    @Test fun memoriaSinDatoYConDatos() {
        val e = EstadoTrading52()
        assertTrue(Habilidades183.memoria183(e)
            .contains("SIN DATO"))
        e.resultados.addAll(listOf(50.0, -20.0, 30.0))
        val m = Habilidades183.memoria183(e)
        assertTrue(m.contains("Cerradas: 3"))
        assertTrue(m.contains("Postmortem"))
    }

    @Test fun backtestAuditadoFueraDeMuestra() {
        val serie = (1..100).map { 100.0 + it * 0.5 }
        val b = Habilidades183.backtest183(serie)
        assertNotNull(b.dentroMuestraPct)
        assertNotNull(b.fueraMuestraPct)
        assertTrue(b.texto.contains("Fuera de muestra"))
        assertTrue(b.texto.contains("Costo declarado"))
        assertTrue(Habilidades183.backtest183(
            listOf(1.0, 2.0)).texto.contains("SIN DATO"))
    }

    @Test fun ictYPatronesConDatosReales() {
        val velas = (0 until 20).map { i ->
            val base = 100.0 + i
            Vela(i * 1000L, base, base + 2, base - 1,
                base + 1, 10.0) }
        val ict = Habilidades183.ict183(velas)
        assertTrue(ict.contains("Bloque de ordenes"))
        assertTrue(ict.contains("liquidez"))
        assertTrue(Habilidades183.ict183(emptyList())
            .contains("SIN DATO"))
        val serie = (1..60).map { 100.0 + it }
        assertTrue(Habilidades183.patrones183(serie)
            .contains("Hombro-cabeza-hombro"))
    }

    @Test fun dayTradingYFundamentalYCripto() {
        val serie = (1..30).map { 100.0 + it }
        assertTrue(Habilidades183.dayTrading183(
            mapOf("btc" to quote("btc", 2.0, serie, 1.5)))
            .contains("BTC 1 h"))
        assertTrue(Habilidades183.dayTrading183(emptyMap())
            .contains("SIN DATO"))
        assertTrue(Habilidades183.fundamental183(
            emptyList(), emptyList(), 0L)
            .contains("PROXIMAMENTE"))
        assertTrue(Habilidades183.cripto183(100000.0)
            .contains("DCA"))
        assertTrue(Habilidades183.cripto183(null)
            .contains("SIN DATO"))
    }

    @Test fun licenciasEnAcercaDeYVersion183() {
        val acerca = leer("ajustes/AcercaDe.kt")
        assertTrue(acerca.contains(
            "tradermonty/claude-trading-skills"))
        assertTrue(acerca.contains("licencia MIT"))
        assertTrue(acerca.contains(
            "SKE-Labs/agent-trading-skills"))
        assertTrue(acerca.contains("Apache 2.0"))
        val panel = leer("trading/ComplementosTrading.kt")
        assertTrue(panel.contains("PRÓXIMAMENTE"))
        assertTrue(panel.contains("sin votar"))
        val gradle = File("build.gradle.kts").readText()
        assertTrue(gradle.contains(VersionActual.CODIGO_GRADLE))
        assertTrue(gradle.contains(VersionActual.NOMBRE))
    }
}
